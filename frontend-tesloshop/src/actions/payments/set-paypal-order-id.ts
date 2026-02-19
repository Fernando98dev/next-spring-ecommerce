
"use server";

import { auth } from "@/auth.config";
import { revalidatePath } from "next/cache";

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8083";

export const setPaypalOrderId = async (orderId: string, paypalOrderId: string) => {
    try {
        if (!orderId || !paypalOrderId) {
            return { ok: false, message: "Faltan datos" };
        }

        const session = await auth();

        if (!session?.user?.accessToken) {
            return { ok: false, message: "No autenticado" };
        }

        const resp = await fetch(
            `${API_BASE}/api/orders/${orderId}/paypal-order-id`,
            {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${session.user.accessToken}`,
                },
                body: JSON.stringify({ paypalOrderId }),
                cache: "no-store",
            }
        );

        if (!resp.ok) {
            const text = await resp.text();

            // intenta leer json si vino como json
            try {
                const json = JSON.parse(text);
                return { ok: false, message: json.message ?? text };
            } catch {
                return { ok: false, message: text };
            }
        }

        // si quieres refrescar páginas relacionadas con la orden
        revalidatePath(`/orders/${orderId}`);
        revalidatePath(`/checkout/${orderId}`);

        return { ok: true };
    } catch (error) {
        console.log(error);
        return { ok: false, message: "Error inesperado" };
    }
};

