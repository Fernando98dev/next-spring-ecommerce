export const revalidate = 0;

// https://tailwindcomponents.com/component/hoverable-table
import { getPaginatedProductsWithImages } from "@/actions";
import { Pagination, ProductImage } from "@/components";
import { Title } from "@/components/ui/title/Title";
import Image from "next/image";

import Link from "next/link";
import { redirect } from "next/navigation";
import { IoCardOutline } from "react-icons/io5";
import { currencyFormat } from '../../../../utils/currencyFormat';

interface Props {
    searchParams: Promise<{
        page?: string;
        size?: string;
    }>;
}

export default async function OrdersPage({ searchParams }: Props) {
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
        <>
            <Title title="Mantenimiento de productos" />


            <div className="mb-10">
                <table className="min-w-full">
                    <thead className="bg-gray-200 border-b">
                        <tr>
                            <th
                                scope="col"
                                className="text-sm font-medium text-gray-900 px-6 py-4 text-left"
                            >
                                Imagen
                            </th>
                            <th
                                scope="col"
                                className="text-sm font-medium text-gray-900 px-6 py-4 text-left"
                            >
                                Titulo
                            </th>
                            <th
                                scope="col"
                                className="text-sm font-medium text-gray-900 px-6 py-4 text-left"
                            >
                                Precio
                            </th>
                            <th
                                scope="col"
                                className="text-sm font-medium text-gray-900 px-6 py-4 text-left"
                            >
                                Género
                            </th>
                            <th
                                scope="col"
                                className="text-sm font-medium text-gray-900 px-6 py-4 text-left"
                            >
                                Inventario
                            </th>
                            <th
                                scope="col"
                                className="text-sm font-medium text-gray-900 px-6 py-4 text-left"
                            >
                                Tallas
                            </th>
                        </tr>
                    </thead>
                    <tbody>
                        {products.map((product) => (
                            <tr
                                key={product.id}
                                className="bg-white border-b transition duration-300 ease-in-out hover:bg-gray-100"
                            >
                                <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                                    <Link href={`/product/${product.slug}`}>
                                        <ProductImage
                                            src={product.productImages[0]}
                                            width={80}
                                            height={80}
                                            alt={product.title}
                                            className="w-20 h-20 object-cover rounded"
                                        />
                                    </Link>
                                </td>
                                <td className="text-sm text-gray-900 font-light px-6 py-4 whitespace-nowrap">
                                    <Link
                                        href={`/admin/product/${product.slug}`}
                                        className="hover:underline"
                                    >
                                        {product.title}
                                    </Link>
                                </td>
                                <td className="text-sm font-bold  text-gray-900 px-6 py-4 whitespace-nowrap">
                                    {currencyFormat(product.price)}
                                </td>

                                <td className="text-sm text-gray-900 font-light px-6 py-4 whitespace-nowrap">
                                    {product.gender}
                                </td>

                                <td className="text-sm text-gray-900 font-bold px-6 py-4 whitespace-nowrap">
                                    {product.inStock}
                                </td>

                                <td className="text-sm text-gray-900 font-bold px-6 py-4 whitespace-nowrap">
                                    {product.sizes.join(", ")}
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>

                <Pagination totalPages={data.totalPages} />
            </div>
        </>
    );
}