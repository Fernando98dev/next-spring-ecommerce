import { NextResponse } from "next/server";
import { cookies } from "next/headers";

export async function POST(req: Request) {
    try {
        const body = await req.json();
        const { orderId, paypalOrderId } = body;

        if (!orderId || !paypalOrderId) {
            return NextResponse.json(
                { ok: false, message: "Faltan datos" },
                { status: 400 }
            );
        }

        const token = (await cookies()).get("token")?.value;

        if (!token) {
            return NextResponse.json(
                { ok: false, message: "No autenticado" },
                { status: 401 }
            );
        }

        const resp = await fetch(
            `http://localhost:8083/api/orders/${orderId}/paypal-order-id`,
            {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({ paypalOrderId }),
            }
        );

        if (!resp.ok) {
            const text = await resp.text();
            return NextResponse.json(
                { ok: false, message: text },
                { status: resp.status }
            );
        }

        const data = await resp.json();

        return NextResponse.json({ ok: true, order: data });

    } catch (error) {
        console.log(error);
        return NextResponse.json(
            { ok: false, message: "Error interno" },
            { status: 500 }
        );
    }
}
