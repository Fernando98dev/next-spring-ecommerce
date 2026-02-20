'use server'

import { auth } from "@/auth.config";

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";

export const getOrdersAdmin = async () => {

    const session = await auth();

    const role = session?.user?.role;
    const token = session?.user?.accessToken; // 🔥 necesario

    if (role !== 'ROLE_ADMIN' || !token) {
        return { ok: false, orders: [] };
    }

    try {

        const resp = await fetch(`${API_BASE}/api/admin/orders`, {
            method: "GET",
            headers: {
                Authorization: `Bearer ${token}`, // 🔥 AQUÍ ESTÁ LA CLAVE
            },
            cache: "no-store",
        });

        if (!resp.ok) {
            const errorText = await resp.text();
            console.log("ORDER ERROR:", errorText);
            return { ok: false, orders: [] };
        }

        const orders = await resp.json();

        return {
            ok: true,
            orders,
        };

    } catch (error) {
        console.log("ORDER ERROR:", error);
        return { ok: false, orders: [] };
    }
};