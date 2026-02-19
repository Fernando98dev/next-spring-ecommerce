package com.fernando.backend.tesloshop.backend_tesloshop.controllers;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.LoginRequestDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.LoginResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.UserResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.UserRepositorie;
import com.fernando.backend.tesloshop.backend_tesloshop.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepositorie userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto dto) {

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole());

        UserResponseDto userDto = new UserResponseDto(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getRole());

        return ResponseEntity.ok(new LoginResponseDto(userDto, token));
    }
}
