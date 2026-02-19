"use server";

import { auth } from "@/auth.config";
import { revalidatePath } from "next/cache";

const API_BASE = process.env.API_BASE ?? "http://localhost:8083";

export const getOrdersByUser = async () => {
    const session = await auth();
    const userId = session?.user.id;
    if (!userId) {
        return { ok: false };
    }
    try {


        const resp = await fetch(`${API_BASE}/api/orders/by-user/${userId}`, {
            method: "GET",
            cache: "no-store",
        });

        if (!resp.ok) {
            const errorBody = await resp.text();

            console.log("GET ORDERS BY USER ERROR:", errorBody);

            return {
                ok: false,
                orders: [],
                message: "No se pudieron obtener las órdenes",
            };
        }

        const orders = await resp.json();

        return {
            ok: true,
            orders,
        };
    } catch (error) {
        console.log("GET ORDERS BY USER ERROR:", error);

        return {
            ok: false,
            orders: [],
            message: "Error inesperado",
        };
    }
};
