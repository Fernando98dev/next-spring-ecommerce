package com.fernando.backend.tesloshop.backend_tesloshop.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.AdminUserResponse;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.UserDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.mapper.DtoMapperUser;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Role;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.RegisterRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.UserRequest;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.UserRepositorie;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepositorie repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        List<User> users = (List<User>) repository.findAll();
        return users
                .stream()
                .map(u -> DtoMapperUser.builder().setUser(u).build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findByEmail(String email) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con email: " + email));

        return DtoMapperUser.builder().setUser(user).build();
    }

    @Transactional
    @Override
    public UserDto register(RegisterRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("EMAIL_TAKEN");
        }

        User user = new User();
        String role = "ROLE_USER";
        user.setUsername(request.getName());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role); // <-- CLAVE
        User saved = repository.save(user);

        return DtoMapperUser.builder().setUser(saved).build();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> findById(Long id) {
        return repository.findById(id).map(u -> DtoMapperUser
                .builder()
                .setUser(u)
                .build());

    }

    @Override
    @Transactional
    public UserDto save(User user) {
        String role = "ROLE_USER";
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(role);

        return DtoMapperUser.builder().setUser(repository.save(user)).build();
    }

    @Override
    @Transactional
    public Optional<UserDto> update(UserRequest user, Long id) {
        Optional<User> o = repository.findById(id);
        User userOptional = null;
        if (o.isPresent()) {
            User userDb = o.orElseThrow();
            userDb.setUsername(user.getUsername());
            userDb.setEmail(user.getEmail());
            userOptional = repository.save(userDb);
        }
        return Optional.ofNullable(DtoMapperUser.builder().setUser(userOptional).build());
    }

    @Override
    @Transactional
    public void remove(Long id) {
        repository.deleteById(id);
    }

    public List<AdminUserResponse> getAllUsersAdmin() {
        return repository.findAll()
                .stream()
                .map(user -> new AdminUserResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getUsername(),
                        user.getRole()))
                .toList();
    }

    @Override
    @Transactional
    public AdminUserResponse updateUserRole(Long userId, String role) {
        User user = repository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!role.equals("ROLE_ADMIN") && !role.equals("ROLE_USER")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        }

        user.setRole(role);
        repository.save(user); // 👈 importante

        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getRole());
    }

}
