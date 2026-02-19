package com.fernando.backend.tesloshop.backend_tesloshop.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.UpdateProductRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.services.ProductService;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    // ✅ PUT /api/admin/products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody UpdateProductRequest request) {

        return ResponseEntity.ok(productService.updateProduct(id, request));
    }
}
