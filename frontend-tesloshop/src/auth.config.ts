import type { NextAuthConfig } from "next-auth";
import NextAuth from "next-auth";
import Credentials from "next-auth/providers/credentials";
import { z } from "zod";

export const authConfig: NextAuthConfig = {
    pages: {
        signIn: "/auth/login",
        newUser: "/auth/new-account",
    },

    callbacks: {
        authorized({ auth, request: { nextUrl } }) {
            // por ahora dejamos todo pasar
            return true;
        },

        jwt({ token, user }) {
            if (user) {
                token.id = user.id;
                token.email = user.email;
                token.name = user.name;
                token.role = (user as any).role;
                token.accessToken = (user as any).accessToken;
            }

            return token;
        },

        session({ session, token }) {
            session.user = {
                id: token.id as string,
                email: token.email as string,
                name: token.name as string,
                role: token.role as string,
                accessToken: token.accessToken as string,
            } as any;

            return session;
        },
    },

    providers: [
        Credentials({
            async authorize(credentials) {
                if (!credentials) return null;

                const parsed = z
                    .object({
                        email: z.string().email(),
                        password: z.string().min(1),
                    })
                    .safeParse(credentials);

                if (!parsed.success) {
                    console.log("ZOD FAIL", parsed.error.flatten());
                    return null;
                }

                const { email, password } = parsed.data;

                const backendUrl = process.env.API_BASE_URL ?? "http://localhost:8083";

                let resp: Response;

                try {
                    resp = await fetch(`${backendUrl}/api/auth/login`, {
                        method: "POST",
                        headers: { "Content-Type": "application/json" },
                        body: JSON.stringify({ email, password }),
                        cache: "no-store",
                    });
                } catch (error) {
                    console.log("FETCH ERROR:", error);
                    return null;
                }

                const text = await resp.text();
                console.log("LOGIN STATUS:", resp.status);
                console.log("LOGIN BODY:", text);

                if (!resp.ok) return null;

                let data: any;
                try {
                    data = JSON.parse(text);
                } catch (error) {
                    console.log("JSON PARSE ERROR:", error);
                    return null;
                }

                // 🔥 esto es lo que evita el CredentialsSignin
                if (!data?.user?.id || !data?.token) return null;

                return {
                    id: String(data.user.id),
                    email: data.user.email,
                    name: data.user.username ?? data.user.email,
                    role: data.user.role,
                    accessToken: data.token,
                };
            },
        }),
    ],
};

export const { signIn, signOut, auth, handlers } = NextAuth(authConfig);
