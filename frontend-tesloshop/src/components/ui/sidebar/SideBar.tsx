'use client'
import { logout } from "@/actions"
import { clientLogout } from "@/actions/auth/auth-client"
import { useUIStore } from "@/store"
import clsx from "clsx"
import { useSession } from "next-auth/react"
import Link from "next/link"
import { IoCloseOutline, IoLogInOutline, IoLogOutOutline, IoPeopleOutline, IoPersonOutline, IoSearchOutline, IoShirtOutline, IoTicketOutline } from "react-icons/io5"

export const SideBar = () => {
    const isSideMenuOpen = useUIStore(state => state.isSideMenuOpen);
    const closeSideMenu = useUIStore(state => state.closeSideMenu);
    const { data: session } = useSession();

    const isAuthenticated = !!session?.user;
    const isAdmin = (session?.user.role === 'ROLE_ADMIN');



    return (
        <div>
            {/**Black background */}
            {
                isSideMenuOpen && (
                    <div className="fixed top-0 left-0 w-screen h-screen z-10 bg-black opacity-30"></div>
                )
            }


            {/**Blur */}
            {
                isSideMenuOpen && (
                    <div
                        onClick={() => closeSideMenu()}
                        className="fade-in fixed top-0 left-0 w-screen h-screen z-10 backdrop-filter backdrop-blur-sm"></div>

                )
            }


            {/**Side bar */}
            <nav className={
                clsx(
                    "fixed p-5 right-0 top-0 w-[500px] h-screen bg-white z-20 shadow-2xl transform transition-all duration-300",
                    {
                        "translate-x-full": !isSideMenuOpen
                    }
                )
            }>
                <IoCloseOutline
                    size={50}
                    className="absolute top-5 right-5 cursor-pointer"
                    onClick={() => closeSideMenu()}
                />

                {/* Input */}
                <div className="relative mt-14">
                    <IoSearchOutline size={20} className="absolute top-2 left-2" />
                    <input
                        type="text"
                        placeholder="Search..."
                        className="w-full bg-gray-50 rounded pl-10 py-1 pr-10 border-b-2 text-xl border-gray-200 focus:outline-none focus:border-blue-500"
                    />
                </div>

                {
                    isAuthenticated && (
                        <>
                            {/**Menu */}
                            <Link href="/profile"
                                onClick={() => closeSideMenu()}
                                className="flex items-center mt-10 p-2 hover:bg-gray-100 rounded transition-all">
                                <IoPersonOutline size={30} />
                                <span className="ml-3 text-xl">Profile</span>
                            </Link>

                            <Link
                                href="/orders"
                                onClick={() => closeSideMenu()}
                                className="flex items-center mt-10 p-2 hover:bg-gray-100 rounded transition-all"
                            >
                                <IoTicketOutline size={30} />
                                <span className="ml-3 text-xl">Orders</span>
                            </Link>
                        </>
                    )
                }



                {
                    isAuthenticated && (
                        <button
                            className="flex w-full items-center mt-10 p-2 hover:bg-gray-100 rounded transition-all"
                            onClick={async () => {
                                closeSideMenu();
                                await clientLogout();
                            }}
                        >
                            <IoLogOutOutline size={30} />
                            <span className="ml-3 text-xl">Logout</span>
                        </button>
                    )
                }

                {
                    !isAuthenticated && (
                        <Link
                            href="/auth/login"
                            className="flex items-center mt-10 p-2 hover:bg-gray-100 rounded transition-all"
                            onClick={() => closeSideMenu()}
                        >
                            <IoLogInOutline size={30} />
                            <span className="ml-3 text-xl">Login</span>
                        </Link>
                    )
                }




                {
                    isAdmin && (
                        <>
                            {/* Line Separator */}
                            <div className="w-full h-px bg-gray-200 my-10" />

                            <Link href="/admin/products"
                                className="flex items-center mt-10 p-2 hover:bg-gray-100 rounded transition-all">
                                <IoShirtOutline size={30} />
                                <span className="ml-3 text-xl">Products</span>
                            </Link>

                            <Link
                                href="/admin/orders"
                                onClick={() => closeSideMenu()}
                                className="flex items-center mt-10 p-2 hover:bg-gray-100 rounded transition-all"
                            >
                                <IoTicketOutline size={30} />
                                <span className="ml-3 text-xl">Orders</span>
                            </Link>

                            <Link
                                href="/admin/users"
                                className="flex items-center mt-10 p-2 hover:bg-gray-100 rounded transition-all"
                            >
                                <IoPeopleOutline size={30} />
                                <span className="ml-3 text-xl">Users</span>
                            </Link>
                        </>
                    )
                }
            </nav>

        </div>
    )
}
