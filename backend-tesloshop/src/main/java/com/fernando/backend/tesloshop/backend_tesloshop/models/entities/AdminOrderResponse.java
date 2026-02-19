package com.fernando.backend.tesloshop.backend_tesloshop.models.entities;

import java.time.LocalDateTime;

import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.AdminOrderAddressResponse;

public record AdminOrderResponse(
                String id,
                boolean getIsPaid,
                LocalDateTime paidAt,
                Double total,
                LocalDateTime createdAt,
                String userEmail,
                AdminOrderAddressResponse address) {
}
