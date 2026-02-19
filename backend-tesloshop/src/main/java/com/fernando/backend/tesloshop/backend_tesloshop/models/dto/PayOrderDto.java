package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import lombok.Data;

@Data
public class PayOrderDto {

    private String paypalOrderId; // ID del order creado en PayPal
    private String paypalCaptureId; // ID del capture (cuando se captura el pago)
    private Double amountPaid; // total pagado
    private String currency; // ej: "USD"
}
