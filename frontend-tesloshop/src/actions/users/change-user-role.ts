"use server";

import { auth } from "@/auth.config";
import { revalidatePath } from "next/cache";



export const changeUserRole = async (userId: number, role: string) => {
    const session = await auth();

    if (!session?.user?.accessToken) {
        throw new Error("No access token in session.user");
    }

    const resp = await fetch(
        `${process.env.API_BASE_URL}/api/admin/users/${userId}/role`,
        {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                Authorization: `Bearer ${session.user.accessToken}`,
            },
            body: JSON.stringify({ role: role }),
            cache: "no-store",
        }
    );
    console.log("SESSION:", session);
    console.log("ACCESS TOKEN:", session?.user?.accessToken);

    if (!resp.ok) {
        console.log("BACKEND ERROR STATUS:", resp.status);
        console.log("BACKEND ERROR BODY:", await resp.text());
        throw new Error("Error changing role");
    }

    revalidatePath('/admin/users');

    return await resp.json();
};