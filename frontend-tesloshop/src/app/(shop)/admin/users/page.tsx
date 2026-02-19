export const revalidate = 0;

// https://tailwindcomponents.com/component/hoverable-table
import { getOrdersAdmin } from "@/actions";
import { Title } from "@/components/ui/title/Title";

import { redirect } from "next/navigation";
import { UsersTable } from "./ui/UserTable";
import { getUsersAdmin } from "@/actions/users/get-all-users";





export default async function UsersPage() {
    const { ok, users } = await getUsersAdmin();

    if (!ok) {
        redirect("/auth/login");
    }



    return (
        <>
            <Title title="Mantenimiento de usuarios" />

            <div className="mb-10">
                <UsersTable users={users} />
            </div>
        </>
    );
}
