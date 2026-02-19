package com.fernando.backend.tesloshop.backend_tesloshop.services;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.AdminUserResponse;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.UserDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Role;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.RegisterRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.UserRequest;

public interface UserService {

    AdminUserResponse updateUserRole(Long userId, String role);

    UserDto register(RegisterRequest request);

    List<UserDto> findAll();

    List<AdminUserResponse> getAllUsersAdmin();

    Optional<UserDto> findById(Long id);

    UserDto findByEmail(String email);

    UserDto save(User user);

    Optional<UserDto> update(UserRequest user, Long id);

    void remove(Long id);

}
