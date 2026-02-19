'use server'

import { PaypalOrderStatusResponse } from "@/interfaces";
import { revalidatePath } from "next/cache";
const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8083";

export const paypalCheckPayment = async (paypalOrderId: string | undefined) => {
    const authToken = await getPayPalBearerToken();
    console.log(authToken);

    if (!authToken) {
        return {
            ok: false,
            message: 'nose pudo obtener el token'
        }
    }

    const resp = await verifyPaypalPayment(paypalOrderId, authToken);
    if (!resp) {
        return {
            ok: false,
            message: 'error al verificar el pago'
        }
    }
    const { status, purchase_units } = resp;
    const { custom_id: orderId } = purchase_units[0];
    if (status !== 'COMPLETED') {
        return {
            ok: false,
            message: 'aun no se ha pagado en paypal'
        }
    }

    try {
        console.log(status, purchase_units);

        const res = await fetch(`${API_BASE}/api/orders/${orderId}/pay`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
            },
        });

        if (!res.ok) {
            const text = await res.text();
            console.log("BACKEND ERROR STATUS:", res.status);
            console.log("BACKEND ERROR BODY:", text);

            return {
                ok: false,
                message: `Backend error ${res.status}: ${text}`,
            };
        }


        revalidatePath(`/orders/${orderId}`);

    } catch (error) {
        console.log(error);
        return {
            ok: false,
            message: 'el pago no se pudo realizar'
        }

    }
}

const getPayPalBearerToken = async (): Promise<string | null> => {

    const PAYPAL_CLIENT_ID = process.env.NEXT_PUBLIC_PAYPAL_CLIENT_ID;
    const PAYPAL_SECRET = process.env.PAYPAL_SECRET;
    const oauth2Url = process.env.PAYPAL_OAUTH_URL ?? '';
    const base64Token = Buffer.from(
        `${PAYPAL_CLIENT_ID}:${PAYPAL_SECRET}`,
        'utf-8'
    ).toString('base64');
    const myHeaders = new Headers();
    myHeaders.append("Content-Type", "application/x-www-form-urlencoded");
    myHeaders.append("Authorization", `Basic ${base64Token}`);

    const urlencoded = new URLSearchParams();
    urlencoded.append("grant_type", "client_credentials");

    const requestOptions: RequestInit = {
        method: "POST",
        headers: myHeaders,
        body: urlencoded,
        cache: 'no-store'
    };

    try {
        const result = await fetch(oauth2Url, requestOptions).then(r => r.json())
        return result.access_token;

    } catch (error) {
        console.log(error)
        return null;
    }


}

const verifyPaypalPayment = async (paypalOrderId: string | undefined, bearerToken: string): Promise<PaypalOrderStatusResponse | null> => {
    const paypalOrderUrl = `${process.env.PAYPAL_ORDERS_URL}/${paypalOrderId}`
    const myHeaders = new Headers();
    myHeaders.append("Authorization", `Bearer ${bearerToken}`);

    const requestOptions: RequestInit = {
        method: "GET",
        headers: myHeaders,
        cache: 'no-store'
    };

    try {
        const resp = await fetch(paypalOrderUrl, requestOptions).then(r => r.json());

        return resp;

    } catch (error) {
        console.log(error);
        return null;

    }

}