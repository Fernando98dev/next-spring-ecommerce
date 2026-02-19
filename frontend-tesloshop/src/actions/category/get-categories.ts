"use server";

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8083";

export const getCategories = async () => {
    const resp = await fetch(`${API_BASE}/api/categories`, {
        method: "GET",
        cache: "no-store",
        headers: {
            "Content-Type": "application/json",
        },
    });

    if (!resp.ok) {
        const text = await resp.text();

        console.log("BACKEND ERROR STATUS:", resp.status);
        console.log("BACKEND ERROR BODY:", text);

        return {
            ok: false,
            categories: [],
            message: "No se pudieron cargar las categorías",
        };
    }

    const categories = await resp.json();

    return {
        ok: true,
        categories,
    };
};