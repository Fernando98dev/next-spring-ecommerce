'use server'

import { auth } from "@/auth.config";

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";

export const getOrderById = async (id: string) => {

    const session = await auth();

    const userId = session?.user?.id;
    const token = session?.user?.accessToken; // 🔥 necesario

    if (!userId || !token) {
        return { ok: false };
    }

    try {

        const resp = await fetch(
            `${API_BASE}/api/orders/${id}?userId=${userId}`,
            {
                method: "GET",
                headers: {
                    Authorization: `Bearer ${token}`, // 🔥 CLAVE
                },
                cache: "no-store",
            }
        );

        if (!resp.ok) {
            const errorText = await resp.text();
            console.log("ORDER ERROR:", errorText);
            return { ok: false };
        }

        const order = await resp.json();

        return {
            ok: true,
            order,
        };

    } catch (error) {
        console.log("ORDER ERROR:", error);
        return { ok: false };
    }
};