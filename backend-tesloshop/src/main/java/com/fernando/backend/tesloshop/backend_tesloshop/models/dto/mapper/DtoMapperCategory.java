package com.fernando.backend.tesloshop.backend_tesloshop.models.dto.mapper;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CategoryDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Category;

public class DtoMapperCategory {
    private Category category;

    private DtoMapperCategory() {

    }

    public static DtoMapperCategory builder() {
        return new DtoMapperCategory();
    }

    public DtoMapperCategory setCategory(Category category) {
        this.category = category;
        return this;
    }

    public CategoryDto build() {
        if (category == null) {
            throw new RuntimeException("Debe pasar el entity category!");
        }

        return new CategoryDto(category.getId(), category.getName());
    }
}
