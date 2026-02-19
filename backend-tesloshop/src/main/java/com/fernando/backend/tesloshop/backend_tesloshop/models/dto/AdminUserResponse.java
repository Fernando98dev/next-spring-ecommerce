package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Role;

public record AdminUserResponse(
        Long id,
        String email,
        String username,
        String role) {

    public AdminUserResponse(Long id, String email, String username, String role) {
        // TODO Auto-generated constructor stub
        this.id = id;
        this.email = email;
        this.username = username;
        this.role = role;
    }

}
