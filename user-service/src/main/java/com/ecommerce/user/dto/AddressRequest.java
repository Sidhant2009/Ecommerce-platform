package com.ecommerce.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AddressRequest {
    @NotBlank private String addressType;
    @Size(max = 50) private String label;
    @Size(max = 100) private String fullName;
    @NotBlank private String street;
    private String street2;
    @NotBlank private String city;
    @NotBlank private String state;
    @NotBlank private String zipCode;
    @NotBlank private String country;
    private String phone;
    private Boolean isDefault;
}