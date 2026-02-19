package com.fernando.backend.tesloshop.backend_tesloshop.models.dto.mapper;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.ProductDto;

public class DtoMapperProduct {
    private Product product;

    private DtoMapperProduct() {
    }

    public static DtoMapperProduct builder() {
        return new DtoMapperProduct();
    }

    public DtoMapperProduct setProduct(Product product) {
        this.product = product;
        return this;
    }

    public ProductDto build() {
        if (product == null) {
            throw new RuntimeException("Debe pasar el entity product!");
        }

        return new ProductDto(this.product.getId(),
                this.product.getTitle(),
                this.product.getDescription(),
                this.product.getInStock(),
                this.product.getPrice(),
                this.product.getSlug());
    }
}
