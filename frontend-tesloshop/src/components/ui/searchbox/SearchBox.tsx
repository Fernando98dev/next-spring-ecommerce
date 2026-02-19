"use client";

import { useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { IoSearchOutline } from "react-icons/io5";

export const SearchBox = () => {
    const router = useRouter();
    const searchParams = useSearchParams();
    const [query, setQuery] = useState("");

    useEffect(() => {
        setQuery(searchParams.get("query") ?? "");
    }, [searchParams]);

    const onSubmit = (e: React.FormEvent) => {
        e.preventDefault();

        const params = new URLSearchParams(searchParams.toString());
        const q = query.trim();

        if (!q) return;

        params.set("query", q);
        params.set("page", "1");

        router.push(`/search?${params.toString()}`);
    };

    return (
        <form onSubmit={onSubmit} className="flex items-center">
            <button className="mx-2" type="submit" aria-label="Search">
                <IoSearchOutline className="w-5 h-5" />
            </button>

            <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                className="p-2 border rounded-md bg-gray-100"
                placeholder="Search"
            />
        </form>
    );
};