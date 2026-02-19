'use client'

import { QuantitySelector, SizeSelector } from "@/components"
import { CartProduct, Product, Size } from "@/interfaces";
import { useCartStore } from "@/store";
import { useState } from "react";


interface Props {
    product: Product;
}
export const AddToCard = ({ product }: Props) => {
    const addProductTocart = useCartStore(state => state.addProductToCart);
    const [size, setSize] = useState<Size | undefined>();
    const [quantity, setQuantity] = useState(1);
    const [posted, setPosted] = useState(false);

    const addToCard = () => {
        setPosted(true);
        if (!size) return;


        const cartProduct: CartProduct = {
            id: product.id,
            slug: product.slug,
            title: product.title,
            price: product.price,
            quantity: quantity,
            size: size,
            image: product.productImages[0],
        }

        addProductTocart(cartProduct);
        setPosted(false);
        setSize(undefined);
        setQuantity(1);
    }
    return (
        <>

            {
                posted && !size && (
                    <span className="mt-2 text-red-500 fade-in">
                        Debe de seleccionar una talla*
                    </span>
                )
            }
            {/*selector de tallas */}
            <SizeSelector selectedSize={size}
                availableSizes={product.sizes ?? []}
                onSizeChanged={setSize} />

            {/*selector de quantity */}
            <QuantitySelector quantity={quantity}
                onQuantityChanged={setQuantity} />

            {/*button */}
            <button
                onClick={addToCard}
                className="btn-primary my-5">Add to cart</button>
        </>
    )
}
