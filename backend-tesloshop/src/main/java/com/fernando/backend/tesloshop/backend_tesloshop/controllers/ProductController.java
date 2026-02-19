package com.fernando.backend.tesloshop.backend_tesloshop.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CategoryDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.ProductDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.services.CategoryService;
import com.fernando.backend.tesloshop.backend_tesloshop.services.ProductService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(originPatterns = "*")
public class ProductController {

    @Autowired
    private ProductService service;

    @GetMapping
    public Page<ProductDto> getProducts(
            @RequestParam(required = false) String gender,
            Pageable pageable) {

        Gender g = null;
        if (gender != null && !gender.isBlank()) {
            g = Gender.valueOf(gender.toUpperCase());
        }

        return service.findAllDto(g, pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> show(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductDto> findBySlug(@PathVariable String slug) {
        return service.findBySlugDto(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}