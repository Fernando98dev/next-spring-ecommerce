export type Sort = { sorted: boolean; unsorted: boolean; empty: boolean };

export type Pageable = {
    pageNumber: number;
    pageSize: number;
    offset: number;
    paged: boolean;
    unpaged: boolean;
    sort: Sort;
};

export type SpringPage<T> = {
    content: T[];
    pageable: Pageable;
    totalPages: number;
    totalElements: number;
    last: boolean;
    first: boolean;
    size: number;
    number: number; // page actual (0-based)
    numberOfElements: number;
    sort: Sort;
    empty: boolean;
};

export type ProductImage = { id: number; position: number; url: string };

export interface Product {
    id: number;
    description: string;
    productImages: string[];
    inStock: number;
    price: number;
    sizes: Size[];
    slug: string;
    tags: string[];
    title: string;
    //type: Type;
    gender: Category;
}

export interface CartProduct {
    id: number;
    slug: string;
    title: string;
    price: number;
    quantity: number;
    size: Size | undefined;
    image: string;
}

type Category = 'men' | 'women' | 'kid' | 'unisex';
export type Size = 'XS' | 'S' | 'M' | 'L' | 'XL' | 'XXL' | 'XXXL';
export type Type = 'shirts' | 'pants' | 'hoodies' | 'hats';