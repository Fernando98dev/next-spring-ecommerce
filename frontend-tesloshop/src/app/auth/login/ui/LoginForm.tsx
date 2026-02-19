"use client";

import { useActionState, useEffect } from 'react';
import Link from "next/link";
import { useFormState, useFormStatus } from "react-dom";


import { IoInformationOutline } from "react-icons/io5";
import clsx from 'clsx';
import { authenticate } from '@/actions';
import { useRouter, useSearchParams } from 'next/navigation';
import { clientLogin } from '@/actions/auth/auth-client';

// import { useRouter } from 'next/navigation';

export const LoginForm = () => {
    const router = useRouter();
    const searchParams = useSearchParams();
    const callbackUrl = searchParams.get('callbackUrl') || '/dashboard';
    const [errorMessage, formAction, isPending] = useActionState(
        authenticate,
        undefined,
    );

    const onSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        const form = new FormData(e.currentTarget);
        const email = String(form.get('email'));
        const password = String(form.get('password'));

        const resp = await clientLogin(email, password);

        if (resp.ok) {
            router.refresh();      // opcional (por si hay server components que leen sesión)
            router.push('/');      // o a donde quieras
        } else {
            // muestra error
        }
    };



    return (
        <form onSubmit={onSubmit} action={formAction} className="flex flex-col  mx-auto mt-4">
            <label htmlFor="email">Correo electrónico</label>
            <input
                className="px-5 py-2 border bg-gray-200 rounded mb-5"
                type="email"
                name="email"
            />

            <label htmlFor="email">Contraseña</label>
            <input
                className="px-5 py-2 border bg-gray-200 rounded mb-5"
                type="password"
                name="password"
            />

            <div
                className="flex h-8 items-end space-x-1"
                aria-live="polite"
                aria-atomic="true"
            >

            </div>

            {errorMessage === "CredentialsSignin" && (
                <div className="flex flex-row mb-2">
                    <IoInformationOutline className="h-5 w-5 text-red-500" />
                    <p className="text-sm text-red-500">
                        Credenciales no son correctas
                    </p>
                </div>
            )}

            <LoginButton />
            {/* <button type="submit" className="btn-primary">
        Ingresar
      </button> */}

            {/* divisor l ine */}
            <div className="flex items-center my-5">
                <div className="flex-1 border-t border-gray-500"></div>
                <div className="px-2 text-gray-800">O</div>
                <div className="flex-1 border-t border-gray-500"></div>
            </div>

            <Link href="/auth/new-account" className="btn-secondary text-center">
                Crear una nueva cuenta
            </Link>
        </form>
    );
};

function LoginButton() {
    const { pending } = useFormStatus();

    return (
        <button
            type="submit"
            className={clsx({
                "btn-primary": !pending,
                "btn-disabled": pending
            })}
            disabled={pending}
        >
            Ingresar
        </button>
    );
}