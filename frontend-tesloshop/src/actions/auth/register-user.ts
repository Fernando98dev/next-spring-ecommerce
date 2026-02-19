'use server';

import { z } from 'zod';
const API_BASE = process.env.API_BASE_URL ?? "http://localhost:8080";

const RegisterSchema = z.object({
    name: z.string().min(1, 'Nombre requerido'),
    email: z.string().email('Email inválido'),
    password: z.string().min(6, 'Mínimo 6 caracteres'),
});

export async function registerUser(inputs: unknown) {
    const parsed = RegisterSchema.safeParse(inputs);

    if (!parsed.success) {
        return {
            ok: false,
            fieldErrors: parsed.error.flatten().fieldErrors,
        };
    }

    const resp = await fetch(`${API_BASE}/api/users/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(parsed.data),
        cache: 'no-store',
    });

    if (resp.status === 409) {
        return { ok: false, message: 'Email ya registrado' };
    }

    if (!resp.ok) {
        const data = await resp.json().catch(() => null);
        return { ok: false, message: data?.error ?? 'No se pudo registrar' };
    }

    const user = await resp.json();
    return { ok: true, user };
}