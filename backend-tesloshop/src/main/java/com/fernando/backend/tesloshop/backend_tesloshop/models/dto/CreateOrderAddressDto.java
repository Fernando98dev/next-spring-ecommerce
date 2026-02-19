package com.fernando.backend.tesloshop.backend_tesloshop.models.dto;

import lombok.Data;

@Data
public class CreateOrderAddressDto {

    private String firstName;
    private String lastName;
    private String address;
    private String address2;
    private String postalCode;
    private String city;
    private String phone;
    private String countryId;
}
