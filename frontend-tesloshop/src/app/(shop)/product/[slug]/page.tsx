import { getProductBySlug } from "@/actions";
import { ProductMobileSlideshow, ProductSlideshow, QuantitySelector, SizeSelector } from "@/components";
import { StockLabel } from "@/components/ui/stock-label/StockLabel";
import { titleFont } from "@/config/font";
import { initialData } from "@/seed/seed";
import { notFound } from "next/navigation";
import { AddToCard } from "./ui/AddToCard";

interface Props {
    params: Promise<{ slug: string }>

}

export default async function ProductPage({ params }: Props) {
    const { slug } = await params;
    if (!slug) return null;
    const product = await getProductBySlug(slug);

    if (!product) {
        notFound();
    }

    return (
        <div className="mt-5 mb-20 grid grid-cols-1 md:grid-cols-3 gap-3">
            {/* Slideshow */}
            <div className="col-span-1 md:col-span-2">
                <ProductMobileSlideshow
                    images={product.productImages ?? []}
                    title={product.title}
                    className="block md:hidden"
                />
                <ProductSlideshow
                    images={product.productImages ?? []}
                    title={product.title}
                    className="hidden md:block"
                />
            </div>

            {/* Detalles */}
            <div className="col-span-1 px-5">
                <StockLabel slug={slug} />

                <h1
                    className={`${titleFont.className} antialiased font-bold text-xl`}
                >
                    {product.title}
                </h1>

                <p className="text-lg mb-5">${product.price}</p>

                <AddToCard product={product} />

                <h3 className="font-bold text-sm">Description</h3>
                <p className="font-light">{product.description}</p>
            </div>
        </div>
    );
}
