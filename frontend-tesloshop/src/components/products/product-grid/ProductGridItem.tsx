'use client'
import Image from 'next/image';
import { Product } from '../../../interfaces/product.interface';
import Link from 'next/link';
import { useState } from 'react';

interface Props {
    product: Product;
}

export const ProductGridItem = ({ product }: Props) => {
    const [displayImage, setDisplayImage] = useState(product.productImages[0])

    return (
        <div className='rounded-md overflow-hidden fade-in'>

            <Link href={`/product/${product.slug}`}>
                <Image src={`/products/${displayImage}`}
                    alt={product.title} width={500} height={500}
                    onMouseEnter={() => setDisplayImage(product.productImages[1])}
                    onMouseLeave={() => setDisplayImage(product.productImages[0])}
                    className='w-full object-cover rounded' />
            </Link>

            <div className='p-4 flex flex-col'>
                <Link className='hover:text-blue-600' href={`/product/${product.slug}`}>
                    {product.title}
                </Link>
                <span className='font-bold'>${product.price}</span>

            </div>
        </div>
    )
}
