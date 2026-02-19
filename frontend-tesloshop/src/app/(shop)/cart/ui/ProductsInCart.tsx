'use client'

import { QuantitySelector } from "@/components"
import { useCartStore } from "@/store";
import Image from "next/image";
import Link from "next/link";
import { CartProduct } from '../../../../interfaces/product.interface';
import { useEffect, useState } from "react";


export const ProductsInCart = () => {
    const updatedProductQuantity = useCartStore(
        (state) => state.updateProductQuantity
    );
    const removeProductFromCart = useCartStore(
        (state) => state.removeCartItem
    );
    const [loaded, setLoaded] = useState(false);
    const productsInCart = useCartStore(state => state.cart);


    useEffect(() => {
        setLoaded(true);
    }, [])

    if (!loaded) {
        return <p>Loading...</p>
    }
    return (
        <>
            {productsInCart.map((product: CartProduct) => (
                <div key={`${product.slug}-${product.size}`} className="flex mb-5">
                    <Image
                        src={
                            typeof product.image === 'string' && product.image.trim().length > 0
                                ? `/products/${product.image.trim()}`
                                : '/placeholder.jpg'
                        }

                        width={100}
                        height={100}
                        style={{
                            width: "100px",
                            height: "100px",
                        }}
                        alt={product.title}
                        className="mr-5 rounded"
                    />

                    <div>


                        <Link
                            className="hover:underline cursor-pointer"
                            href={`/product/${product.slug}`}>
                            {product.size} - {product.title}
                        </Link>

                        <p>${product.price}</p>
                        <QuantitySelector
                            quantity={product.quantity}
                            onQuantityChanged={(value) =>
                                updatedProductQuantity(product, value)
                            }
                        />

                        <button

                            className="underline mt-3"
                            onClick={() => removeProductFromCart(product)}>Remover</button>
                    </div>
                </div>
            ))}
        </>
    )
}
