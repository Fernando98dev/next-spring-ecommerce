package com.fernando.backend.tesloshop.backend_tesloshop.models.dto.mapper;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Order;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.OrderAddressResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.OrderItemResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.OrderResponseDto;

public class DtoMapperOrder {

    private OrderResponseDto mapToDto(Order order) {

        OrderResponseDto dto = new OrderResponseDto();

        dto.setId(order.getId());
        dto.setSubTotal(order.getSubTotal());
        dto.setTax(order.getTax());
        dto.setTotal(order.getTotal());
        dto.setItemsInOrder(order.getItemsInOrder());
        dto.setIsPaid(order.getIsPaid());
        dto.setPaidAt(order.getPaidAt());
        dto.setCreatedAt(order.getCreatedAt());

        // User.id es Long
        dto.setUserId(order.getUser().getId());

        dto.setItems(
                order.getOrderItems()
                        .stream()
                        .map(item -> {
                            OrderItemResponseDto itemDto = new OrderItemResponseDto();
                            itemDto.setProductId(item.getProduct().getId()); // Long
                            itemDto.setProductName(item.getProduct().getTitle());
                            itemDto.setQuantity(item.getQuantity());
                            itemDto.setPrice(item.getPrice());
                            itemDto.setSize(item.getSize().name());

                            String image = null;

                            if (item.getProduct().getProductImages() != null
                                    && !item.getProduct().getProductImages().isEmpty()) {
                                image = item.getProduct().getProductImages().get(0).getUrl();
                            }

                            itemDto.setImage(image);
                            return itemDto;
                        })
                        .toList());

        if (order.getOrderAddress() != null) {
            OrderAddressResponseDto addressDto = new OrderAddressResponseDto();
            addressDto.setFirstName(order.getOrderAddress().getFirstName());
            addressDto.setLastName(order.getOrderAddress().getLastName());
            addressDto.setAddress(order.getOrderAddress().getAddress());
            addressDto.setAddress2(order.getOrderAddress().getAddress2());
            addressDto.setCity(order.getOrderAddress().getCity());
            addressDto.setPostalCode(order.getOrderAddress().getPostalCode());
            addressDto.setPhone(order.getOrderAddress().getPhone());

            if (order.getOrderAddress().getCountry() != null) {
                addressDto.setCountry(
                        order.getOrderAddress().getCountry().getName());
            }

            dto.setAddress(addressDto);
        }

        return dto;
    }

}
