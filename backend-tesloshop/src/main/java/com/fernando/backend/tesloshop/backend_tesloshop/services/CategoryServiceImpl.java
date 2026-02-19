package com.fernando.backend.tesloshop.backend_tesloshop.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CategoryDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.mapper.DtoMapperCategory;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Category;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.CategoryRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.CategoryRepositorie;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepositorie repository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        List<Category> category = (List<Category>) repository.findAll();
        return category
                .stream()
                .map(c -> DtoMapperCategory.builder().setCategory(c).build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryDto> findById(Long id) {
        return repository.findById(id)
                .map(category -> DtoMapperCategory.builder().setCategory(category).build());
    }

    @Override
    @Transactional
    public CategoryDto save(Product product) {
        return null;
    }

    @Override
    public Optional<CategoryDto> update(CategoryRequest category, Long id) {
        Optional<Category> o = repository.findById(id);
        Category categoryOptional = null;
        if (o.isPresent()) {
            Category categoryDb = o.orElseThrow();
            categoryDb.setName(category.getName());
            categoryOptional = repository.save(categoryDb);
        }
        return Optional.ofNullable(DtoMapperCategory.builder().setCategory(categoryOptional).build());

    }

    @Override
    public void remove(Long id) {
        repository.deleteById(id);
    }

}
