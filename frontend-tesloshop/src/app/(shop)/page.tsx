import { getPaginatedProductsWithImages } from "@/actions";
import { Pagination, ProductGrid } from "@/components";
import { Title } from "@/components/ui/title/Title";
import { titleFont } from "@/config/font";
import { ProductImage } from "@/interfaces";
import { initialData } from "@/seed/seed";
import Image from "next/image";
import { redirect } from "next/navigation";

const products = initialData.products;

interface Props {
  searchParams: Promise<{
    page?: string;
    size?: string;
  }>;
}
export default async function Home({ searchParams }: Props) {
  const sp = await searchParams;

  // UI suele ser 1-based; backend Spring Page es 0-based
  const pageUi = Number(sp.page ?? "1");
  const size = Number(sp.size ?? "10");
  const page = Math.max(0, pageUi - 1);

  const data = await getPaginatedProductsWithImages({ page, size, sort: "title,asc" });
  const products = data.content.map((p) => {
    const images = p.productImages?.slice(0, 2).map((img) => img) ?? [];
    return { ...p, images };

  });

  if (products.length === 0) {
    redirect("/");
  }

  return (
    <div>
      <Title
        title="Tienda"
        subtitle="Todos los productos"
        className="mb-2"
      />

      <ProductGrid products={products} />

      <Pagination totalPages={data.totalPages} />
    </div>
  );
}
