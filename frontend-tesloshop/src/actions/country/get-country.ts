'use server'
import { Country } from "@/interfaces";

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";

export const getCountries = async (): Promise<Country[]> => {
    const resp = await fetch(`${API_BASE}/api/countries`, {
        cache: "no-store",
    });

    if (!resp.ok) {
        throw new Error("Error fetching countries");
    }

    return resp.json();
};
