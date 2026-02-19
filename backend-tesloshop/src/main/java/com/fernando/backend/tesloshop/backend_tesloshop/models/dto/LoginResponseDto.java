package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

public record LoginResponseDto(
        UserResponseDto user,
        String token) {
}
