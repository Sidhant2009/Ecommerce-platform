package com.ecommerce.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AddressDto {
    private Long id;
    private Long userId;
    private String addressType;
    private String label;
    private String fullName;
    private String street;
    private String street2;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String phone;
    private Boolean isDefault;
}