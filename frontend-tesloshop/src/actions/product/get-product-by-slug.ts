"use server";

import { Product } from "@/interfaces";
const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";
export const getProductBySlug = async (slug: string): Promise<Product | null> => {
    try {
        const url = `${API_BASE}/api/products/slug/${encodeURIComponent(slug)}`;

        const resp = await fetch(url, { cache: "no-store" });

        if (resp.status === 404) return null;
        if (!resp.ok) throw new Error("Error fetching product");

        const data = await resp.json();

        return data;
    } catch (error) {
        console.error(error);
        return null;
    }
};
