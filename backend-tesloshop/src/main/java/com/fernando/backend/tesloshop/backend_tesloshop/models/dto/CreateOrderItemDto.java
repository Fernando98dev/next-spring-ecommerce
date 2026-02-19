package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Size;

import lombok.Data;

@Data
public class CreateOrderItemDto {

    private Long productId;
    private Integer quantity;
    private Double price;
    private Size size;

    // ✅ NUEVO
    private String image;
}
