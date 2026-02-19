package com.fernando.backend.tesloshop.backend_tesloshop.controllers;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CreateOrderDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.PayOrderDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.SetPaypalOrderIdDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Order;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.OrderResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.services.OrderService;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(
            @RequestBody CreateOrderDto dto,
            @RequestParam Long userId) {
        Order order = orderService.createOrder(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.mapToDto(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrderById(
            @PathVariable String id,
            @RequestParam Long userId) {
        OrderResponseDto order = orderService.getOrderByIdAndUser(id, userId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<OrderResponseDto>> getOrdersByUser(
            @PathVariable Long userId) {
        List<OrderResponseDto> orders = orderService.getOrdersByUser(userId);
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<OrderResponseDto> payOrder(
            @PathVariable String id,
            @RequestParam Long userId,
            @RequestBody PayOrderDto dto) {
        OrderResponseDto order = orderService.payOrder(id, dto, userId);
        return ResponseEntity.ok(order);
    }

    @PatchMapping("/{orderId}/paypal-order-id")
    public OrderResponseDto setPaypalOrderId(
            @PathVariable String orderId,
            @RequestBody SetPaypalOrderIdDto dto) {
        return orderService.setPaypalOrderId(orderId, dto.getPaypalOrderId());
    }

    @PutMapping("/{orderId}/pay")
    public ResponseEntity<Order> markPaid(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.markOrderAsPaid(orderId));
    }

}
