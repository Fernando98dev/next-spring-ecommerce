import { getCategories, getProductBySlug } from "@/actions";
import { Title } from "@/components/ui/title/Title";
import { redirect } from "next/navigation";
import { ProductForm } from "./ui/ProductForm";

interface Props {
    params: Promise<{ slug: string }>
}

export default async function ProductPage({ params }: Props) {
    const { slug } = await params;
    const [product] = await Promise.all([
        getProductBySlug(slug),

    ]);
    const { categories } = await getCategories();
    if (!product) {
        redirect('admin/products');
    }

    const title = (slug === 'new') ? 'Nuevo producto' : 'Editar producto'
    return (
        <>
            <Title title={title} />
            <ProductForm product={product} categories={categories} />
        </>
    );
}