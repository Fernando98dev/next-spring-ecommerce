package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import lombok.Data;

@Data
public class LoginRequestDto {
    private String email;
    private String password;
}
