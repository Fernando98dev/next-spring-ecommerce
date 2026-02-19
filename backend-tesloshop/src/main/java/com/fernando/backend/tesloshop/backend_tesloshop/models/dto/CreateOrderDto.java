package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateOrderDto {

    private Double subTotal;
    private Double tax;
    private Double total;
    private Integer itemsInOrder;

    private List<CreateOrderItemDto> items;
    private CreateOrderAddressDto address;
}
