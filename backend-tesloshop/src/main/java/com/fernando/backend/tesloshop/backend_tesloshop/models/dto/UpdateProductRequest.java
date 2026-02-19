package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Size;

public record UpdateProductRequest(
                String title,
                String slug,
                String description,
                Double price,
                Integer inStock,
                Long categoryId,
                Set<Size> sizes,
                Set<String> tags,
                Gender gender) {
}