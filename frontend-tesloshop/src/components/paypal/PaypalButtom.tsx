"use client";

import { PayPalButtons, usePayPalScriptReducer } from "@paypal/react-paypal-js";
import { CreateOrderActions, CreateOrderData, OnApproveActions, OnApproveData } from "@paypal/paypal-js";
import { paypalCheckPayment, setPaypalOrderId } from "@/actions";

interface Props {
    orderId: string;
    amount: number;
}

export const PaypalButtom = ({ orderId, amount }: Props) => {
    const roundedAmount = Math.round(amount * 100) / 100;
    const [{ isPending }] = usePayPalScriptReducer();

    if (isPending) {
        return (
            <div className="animate-pulse mb-16">
                <div className="h-11 bg-gray-300 rounded" />
                <div className="h-11 bg-gray-300 rounded mt-2" />
            </div>
        );
    }

    const createOrder = async (
        data: CreateOrderData,
        actions: CreateOrderActions
    ): Promise<string> => {
        if (!actions.order) throw new Error("PayPal actions.order no disponible");

        // ✅ 1) IMPORTANTE: await
        const paypalOrderId = await actions.order.create({
            purchase_units: [
                {
                    custom_id: orderId,
                    amount: {
                        currency_code: "USD",
                        value: `${roundedAmount}`,
                    },
                },
            ],
            intent: "CAPTURE",
        });

        const result = await setPaypalOrderId(orderId, paypalOrderId)

        if (!result.ok) {
            throw new Error(result.message);
        }

        return paypalOrderId;


    };

    const onApprove = async (data: OnApproveData, actions: OnApproveActions) => {
        console.log('on Approve');
        const details = await actions.order?.capture();

        if (!details) return;

        await paypalCheckPayment(details.id)
    }

    return <PayPalButtons createOrder={createOrder}
        onApprove={onApprove} />;
};
