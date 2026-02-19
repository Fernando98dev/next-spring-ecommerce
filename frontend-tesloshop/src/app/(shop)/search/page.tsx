import { getPaginatedProductsWithImages } from "@/actions";
import { Pagination, ProductGrid } from "@/components";
import { notFound } from "next/navigation";

export default async function Page({
    searchParams,
}: {
    searchParams?: { query?: string; page?: string };
}) {
    const query = (searchParams?.query ?? "").trim();
    const page = searchParams?.page ? Number(searchParams.page) : 1;
    console.log("SEARCH:", { query, page });
    const data = await getPaginatedProductsWithImages({ page, query });

    if (!data) notFound();

    const products = data.content ?? [];

    return (
        <>
            <ProductGrid products={products} />
            <Pagination totalPages={data.totalPages ?? 1} />
            {products.length === 0 && query && (
                <p className="mt-4">No se encontraron productos para: "{query}"</p>
            )}
        </>
    );
}