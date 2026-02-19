'use client'
import { useUIStore } from "@/store";
import { useRouter } from "next/router";

export const cerrar = () => {
    const router = useRouter();
    const closeMenu = useUIStore((state) => state.closeSideMenu);
    router.reload();
}