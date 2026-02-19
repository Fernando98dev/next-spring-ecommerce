import type { CartProduct } from "@/interfaces";
import { create } from "zustand";
import { persist } from "zustand/middleware";


interface State {
    cart: CartProduct[];

    getTotalItems: () => number;
    getSummaryInformation: () => {
        subTotal: number;
        tax: number;
        total: number;
        itemsInCart: number;
    };

    updateProductQuantity: (product: CartProduct, quantity: number) => void;
    removeCartItem: (product: CartProduct) => void;
    addProductToCart: (product: CartProduct) => void;
    clearCart: () => void;
}

export const useCartStore = create<State>()(
    persist(
        (set, get) => ({
            cart: [],

            getTotalItems: () => {
                const { cart } = get();
                return cart.reduce((total, item) => total + item.quantity, 0);
            },

            getSummaryInformation: () => {
                const { cart } = get();

                const subTotal = cart.reduce(
                    (subTotal, product) => product.quantity * product.price + subTotal,
                    0
                );

                const tax = subTotal * 0.15;
                const total = subTotal + tax;
                const itemsInCart = cart.reduce(
                    (total, item) => total + item.quantity,
                    0
                );

                return {
                    subTotal,
                    tax,
                    total,
                    itemsInCart,
                };
            },

            updateProductQuantity: (item: CartProduct, quantity: number) => {
                const { cart } = get();

                //1.verificar si el producto ya existe en el carrito con la talla seleccionada
                const productInCart = cart.map((product) => {
                    if (item.id === product.id && item.size === product.size) {
                        return { ...product, quantity: quantity };
                    }
                    return product;
                });

                if (!productInCart) {
                    return;
                }

                set({
                    cart: productInCart,
                })

            },

            removeCartItem: (productToRemove: CartProduct) => {
                const { cart } = get();
                const removedProducts = cart.filter((product) => {
                    return !(productToRemove.id === product.id && productToRemove.size === product.size);
                });

                set({
                    cart: removedProducts
                })
            },

            addProductToCart: (product: CartProduct) => {
                const { cart } = get();

                //1.verificar si el producto ya existe en el carrito con la talla seleccionada
                const productInCart = cart.some((item) => (
                    item.id === product.id && item.size === product.size
                ));

                if (!productInCart) {
                    set({
                        cart: [...cart, product]
                    })

                    return;

                }


                const updatedCartProducts = cart.map((item) => {
                    if (item.id === product.id && item.size === product.size) {
                        return { ...item, quantity: item.quantity + product.quantity };
                    }
                    return item;
                }
                )

                set({ cart: updatedCartProducts });


            },

            clearCart: () => {
                set({ cart: [] });
            },

        })
        , {
            name: 'cart-storage',

        }
    )
);

