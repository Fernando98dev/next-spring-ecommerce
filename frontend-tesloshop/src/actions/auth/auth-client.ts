'use client';

import { signIn, signOut } from 'next-auth/react';

export const clientLogin = async (email: string, password: string) => {
    const res = await signIn('credentials', {
        email,
        password,
        redirect: false,
    });

    if (res?.error) {
        return { ok: false, message: res.error };
    }

    return { ok: true };
};

export const clientLogout = async () => {
    await signOut({ redirect: false });
};