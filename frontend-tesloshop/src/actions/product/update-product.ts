"use server";

import { auth } from "@/auth.config";
import { z } from "zod";

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8083";

const productSchema = z.object({
    id: z.coerce.number().min(1),

    title: z.string().min(3).max(255),
    slug: z.string().min(3).max(255),
    description: z.string().min(1),

    price: z.coerce
        .number()
        .min(0)
        .transform((val) => Number(val.toFixed(2))),

    inStock: z.coerce
        .number()
        .min(0)
        .transform((val) => Number(val.toFixed(0))),

    categoryId: z.coerce.number().min(1),

    sizes: z.coerce.string().transform((val) =>
        val
            .split(",")
            .map((s) => s.trim())
            .filter(Boolean)
    ),

    tags: z.coerce.string().transform((val) =>
        val
            .split(",")
            .map((t) => t.trim())
            .filter(Boolean)
    ),

    gender: z.coerce.string().transform((g) => g.trim().toUpperCase()),
});

export const updateProduct = async (formData: FormData) => {
    const data = Object.fromEntries(formData);

    const parsed = productSchema.safeParse(data);

    if (!parsed.success) {
        console.log(parsed.error);
        return { ok: false, message: "Datos inválidos" };
    }

    const product = parsed.data;

    // slug limpio
    const cleanSlug = product.slug
        .trim()
        .toLowerCase()
        .replace(/\s+/g, "-");

    const session = await auth();

    if (!session?.user?.accessToken) {
        return { ok: false, message: "No autenticado" };
    }

    const { id, ...payload } = product;

    const resp = await fetch(`${API_BASE}/api/admin/products/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${session.user.accessToken}`,
        },
        body: JSON.stringify({
            ...payload,
            slug: cleanSlug,
        }),
        cache: "no-store",
    });

    if (!resp.ok) {
        const backendText = await resp.text();
        console.log("BACKEND ERROR STATUS:", resp.status);
        console.log("BACKEND ERROR BODY:", backendText);

        return {
            ok: false,
            message: `Error actualizando producto (${resp.status})`,
        };
    }

    const updated = await resp.json();

    return {
        ok: true,
        updatedProduct: updated,
    };
};