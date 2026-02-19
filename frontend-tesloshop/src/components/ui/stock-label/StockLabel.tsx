'use client'

import { getProductBySlug } from "@/actions";
import { titleFont } from "@/config/font";
import { useEffect, useState } from "react";

interface Props {
    slug: string;
}

export const StockLabel = ({ slug }: Props) => {
    const [stock, setStock] = useState(0);
    const [isLoading, setIsLoading] = useState(true);


    useEffect(() => {
        getStock();

    }, [])


    const getStock = async () => {
        const product = await getProductBySlug(slug);
        setStock(product?.inStock ?? 0);
        setIsLoading(false);
    }

    return (
        <>
            {isLoading ? (
                <h1
                    className={` ${titleFont.className} antialiased font-bold text-lg bg-gray-200 animate-pulse `}
                >
                    &nbsp;
                </h1>
            ) : (
                <h1 className={` ${titleFont.className} antialiased font-bold text-lg`}>
                    Stock: {stock}
                </h1>
            )}
        </>
    )
}

