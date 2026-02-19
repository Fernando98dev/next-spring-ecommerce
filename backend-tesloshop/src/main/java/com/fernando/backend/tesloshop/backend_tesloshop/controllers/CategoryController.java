package com.fernando.backend.tesloshop.backend_tesloshop.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CategoryDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Category;
import com.fernando.backend.tesloshop.backend_tesloshop.services.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    // ✅ GET /api/categories
    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        return ResponseEntity.ok(service.findAll());
    }
}