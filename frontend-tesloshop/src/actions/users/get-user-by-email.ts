"use server";

interface SeedUser {
    email: string;
    password: string;
    name: string;
    role: 'ROLE_ADMIN' | 'ROLE_USER'
}

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";

export const getUserByEmail = async (email: string): Promise<SeedUser | null> => {
    try {
        const resp = await fetch(
            `${API_BASE}/api/users/by-email?email=${encodeURIComponent(email.toLowerCase())}`,
            { cache: "no-store" }
        );

        if (resp.status === 404) return null;
        if (!resp.ok) throw new Error("Error fetching usuarios");

        return resp.json();
    } catch (error) {
        console.error(error);
        return null;
    }
};