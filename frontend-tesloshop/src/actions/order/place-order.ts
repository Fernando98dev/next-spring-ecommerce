'use server'

import { auth } from "@/auth.config";
import { Address, Size } from "@/interfaces";
import { getProductById } from "../product/get-product-by-id";

interface ProductToOrder {
    productId: number;
    quantity: number;
    size: Size;
}

const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";

export const placeOrder = async (productIds: ProductToOrder[], address: Address) => {

    const session = await auth();

    const userId = Number(session?.user.id);

    if (!userId || Number.isNaN(userId)) {
        return {
            ok: false,
            message: "No hay sesión válida de usuario",
        };
    }

    // 1) Traer productos reales
    const products = await Promise.all(
        productIds.map(p => getProductById(p.productId))
    );

    // 2) Validar productos
    for (const item of productIds) {
        const product = products.find(p => p?.id === item.productId);
        if (!product) {
            return {
                ok: false,
                message: `El producto ${item.productId} no existe`,
            };
        }
    }

    // 3) Items en orden
    const itemsInOrder = productIds.reduce((count, p) => count + p.quantity, 0);

    // 4) Crear items EXACTOS para Spring
    const items = productIds.map((item) => {
        const product = products.find(p => p?.id === item.productId)!;

        return {
            productId: item.productId,
            quantity: item.quantity,
            price: product.price, // aunque el backend ya no lo use, lo mandamos
            size: item.size,
            image: product!.productImages[0],
        };
    });

    // 5) Montos
    const subTotal = items.reduce((acc, item) => acc + item.price * item.quantity, 0);
    const tax = subTotal * 0.15;
    const total = subTotal + tax;

    // 6) Address Next -> Spring
    const springAddress = {
        firstName: address.firstName,
        lastName: address.lastName,
        address: address.address,
        address2: address.address2 ?? "",
        postalCode: address.postalCode,
        city: address.city,
        phone: address.phone,

        // tu form guarda country en address.country
        countryId: (address as any).country,
    };

    const payload = {
        subTotal,
        tax,
        total,
        itemsInOrder,
        items,
        address: springAddress,
    };

    // 7) POST al backend
    try {
        const resp = await fetch(`${API_BASE}/api/orders?userId=${userId}`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify(payload),
            cache: "no-store",
        });

        if (!resp.ok) {
            const errorText = await resp.text();

            return {
                ok: false,
                message: errorText || "Error creando la orden",
            };
        }

        const order = await resp.json();

        return {
            ok: true,
            order,
        };

    } catch (error) {
        console.log(error);
        return {
            ok: false,
            message: "Error conectando con el backend",
        };
    }
};
