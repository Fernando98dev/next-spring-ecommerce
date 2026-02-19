export interface User {
    id: number;
    username: string;
    email: string;
    emailVerified?: Date | null;
    password: string;
    role: string;
    image?: string | null;
}