package com.fernando.backend.tesloshop.backend_tesloshop.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.ProductDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Gender;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;

public interface ProductRepositorie
                extends JpaRepository<Product, Long> {

        @EntityGraph(attributePaths = { "productImages", "category" })
        Page<Product> findAll(Pageable pageable);

        @EntityGraph(attributePaths = { "productImages", "category" })
        Page<Product> findByGender(Gender gender, Pageable pageable);

        @Query(value = "select distinct p from Product p left join fetch p.productImages", countQuery = "select count(p) from Product p")
        Page<Product> findAllWithImages(Pageable pageable);

        boolean existsBySlug(String slug);

        @EntityGraph(attributePaths = {
                        "category",
                        "productImages",
                        "sizes",
                        "tags"
        })
        Optional<Product> findBySlug(String slug);

        @EntityGraph(attributePaths = {
                        "category",
                        "productImages",
                        "sizes",
                        "tags"
        })
        Optional<Product> findById(String productId);

}
