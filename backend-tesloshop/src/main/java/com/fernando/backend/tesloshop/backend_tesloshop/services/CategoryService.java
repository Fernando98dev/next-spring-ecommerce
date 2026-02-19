package com.fernando.backend.tesloshop.backend_tesloshop.services;

import java.util.List;
import java.util.Optional;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CategoryDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.CategoryRequest;

public interface CategoryService {
    List<CategoryDto> findAll();

    Optional<CategoryDto> findById(Long id);

    CategoryDto save(Product product);

    void remove(Long id);

    Optional<CategoryDto> update(CategoryRequest category, Long id);
}
