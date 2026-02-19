package com.fernando.backend.tesloshop.backend_tesloshop.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Order;

public interface OrderRepository extends JpaRepository<Order, String> {

        @EntityGraph(attributePaths = {
                        "orderItems",
                        "orderItems.product",
                        "orderAddress",
                        "orderAddress.country"
        })
        List<Order> findAll();

        @EntityGraph(attributePaths = {
                        "orderItems",
                        "orderItems.product",
                        "orderAddress",
                        "orderAddress.country"
        })
        Optional<Order> findById(String id);

        @EntityGraph(attributePaths = {
                        "user",
                        "orderItems",
                        "orderItems.product",
                        "orderAddress",
                        "orderAddress.country"
        })
        List<Order> findByUser_Id(Long userId);

        List<Order> findAllByOrderByCreatedAtDesc();

        @Query("""
                            SELECT o FROM Order o
                            JOIN FETCH o.user
                            LEFT JOIN FETCH o.orderAddress
                            ORDER BY o.createdAt DESC
                        """)
        List<Order> findAllAdmin();
}
