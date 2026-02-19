"use server";

import { Product, SpringPage } from "@/interfaces";

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";

type GetProductsArgs = {
    page?: number;   // UI 1-based (1,2,3...) -> API 0-based
    size?: number;
    sort?: string;
    gender?: string;
    query?: string;
};

export async function getPaginatedProductsWithImages({
    page = 1,
    size = 10,
    sort = "title,asc",
    gender,
    query,
}: GetProductsArgs): Promise<SpringPage<Product>> {

    const pageForApi = Math.max(0, page - 1);

    const params = new URLSearchParams();
    params.set("page", String(pageForApi));
    params.set("size", String(size));
    if (sort) params.set("sort", sort);
    if (gender) params.set("gender", gender);

    const url = `${API_BASE}/api/products?${params.toString()}`;
    const res = await fetch(url, { cache: "no-store" });

    if (!res.ok) {
        console.error("Fetch failed:", res.status, res.statusText);
        throw new Error("Error fetching products");
    }

    const data: SpringPage<Product> = await res.json();

    const q = (query ?? "").trim().toLowerCase();
    if (!q) return data;

    const filtered = (data.content ?? []).filter((p: any) => {
        const title = (p.title ?? "").toLowerCase();
        const tags = Array.isArray(p.tags)
            ? p.tags.map((t: string) => (t ?? "").toLowerCase())
            : String(p.tags ?? "").toLowerCase(); // por si tags viene como string

        const genderValue = String(p.gender ?? "").toLowerCase();

        const inTitle = title.includes(q);
        const inGender = genderValue.includes(q);
        const inTags = Array.isArray(tags)
            ? tags.some((t: string) => t.includes(q))
            : tags.includes(q);

        return inTitle || inTags || inGender;
    });

    return { ...data, content: filtered };
}