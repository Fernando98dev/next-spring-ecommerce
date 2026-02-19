package com.fernando.backend.tesloshop.backend_tesloshop.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Category;

public interface CategoryRepositorie extends JpaRepository<Category, Long> {

    Optional<Category> findById(long id);

    @Query("select u from Category u where u.id=?1")
    Optional<Category> getCategoryById(Long id);

    Optional<Category> findByName(String name);

    Optional<Category> findByNameIgnoreCase(String name);
}
