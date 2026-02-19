package com.fernando.backend.tesloshop.backend_tesloshop.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.ProductDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.UpdateProductRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.ProductRequest;

public interface ProductService {
    Page<Product> findAll(String gender, Pageable page);

    Optional<ProductDto> findById(Long id);

    ProductDto save(Product product);

    Optional<ProductDto> update(ProductRequest product, Long id);

    void remove(Long id);

    Optional<Product> findBySlug(String slug);

    Page<ProductDto> findAllDto(Gender gender, Pageable pageable);

    Optional<ProductDto> findBySlugDto(String slug);

    Object updateProduct(Long id, UpdateProductRequest request);
}
