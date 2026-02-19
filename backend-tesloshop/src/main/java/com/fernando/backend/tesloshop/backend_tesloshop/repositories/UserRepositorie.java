package com.fernando.backend.tesloshop.backend_tesloshop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;

public interface UserRepositorie
        extends JpaRepository<User, Long> {

    Optional<User> findById(long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

}
