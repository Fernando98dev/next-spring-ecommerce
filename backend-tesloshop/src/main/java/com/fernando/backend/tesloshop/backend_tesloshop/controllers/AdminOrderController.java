package com.fernando.backend.tesloshop.backend_tesloshop.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.AdminOrderResponse;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Order;
import com.fernando.backend.tesloshop.backend_tesloshop.services.OrderService;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<AdminOrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrdersAdmin());
    }
}
