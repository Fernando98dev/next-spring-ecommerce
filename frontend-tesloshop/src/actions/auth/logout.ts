'use server';

import { signOut } from '@/auth.config';
import { redirect } from 'next/navigation';
import { cerrar } from './cerrarMenu';


export const logout = async () => {


    await signOut();
    cerrar();
    redirect("/");



}