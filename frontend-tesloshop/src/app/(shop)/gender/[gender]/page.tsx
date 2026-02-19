import { getPaginatedProductsWithImages } from "@/actions";
import { Pagination, ProductGrid } from "@/components";
import { Title } from "@/components/ui/title/Title";
import { Category } from "@/interfaces";
import { initialData } from "@/seed/seed";

type Gender = "men" | "women" | "kid" | "unisex";


interface Props {
    params: Promise<{
        gender: Gender;
    }>;
    searchParams: Promise<{
        page?: string;
        size?: string;
    }>;


}

export default async function GenderPage({ params, searchParams }: Props) {
    const { gender } = await params;
    const genderNormalized = gender.toLowerCase() as Gender;
    const sp = await searchParams;

    const pageUi = Number(sp.page ?? "1");
    const size = Number(sp.size ?? "10");
    const page = Math.max(0, pageUi - 1);

    const data = await getPaginatedProductsWithImages({
        page,
        size,
        sort: "title,asc",
        gender,
    });



    const products = data.content.map((p) => ({
        ...p,
        images: p.productImages?.slice(0, 2).map((img) => img.url) ?? [],
    }));

    const totalPages = Math.ceil(data.totalElements / size);


    const productsByGender = products.filter(
        (p) => p.gender?.toLowerCase() === genderNormalized
    );

    return (
        <div>
            <Title
                title="Tienda"
                subtitle={`Productos para ${gender}`}
                className="mb-2"
            />

            <ProductGrid products={productsByGender} />
            <Pagination totalPages={totalPages} />
        </div>
    );
}
