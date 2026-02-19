"use server";

import { auth } from "../../auth.config"; // <-- ajusta el path si tu auth está en otro lado

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8083";

export const getUsersAdmin = async () => {
    const session = await auth();

    const token = session?.user?.accessToken;

    if (!token) {
        return {
            ok: false,
            users: [],
            message: "No hay token. Inicia sesión de nuevo.",
        };
    }

    const resp = await fetch(`${API_BASE}/api/admin/users`, {
        method: "GET",
        cache: "no-store",
        headers: {
            Authorization: `Bearer ${token}`,
        },
    });

    if (!resp.ok) {
        const text = await resp.text();
        console.log("BACKEND ERROR STATUS:", resp.status);
        console.log("BACKEND ERROR BODY:", text);

        return {
            ok: false,
            users: [],
            message: "No se pudieron cargar los usuarios",
        };
    }

    const users = await resp.json();

    return {
        ok: true,
        users,
    };
};