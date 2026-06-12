package com.ecommerce.seller.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SellerRequest {
    @NotBlank private String businessName;
    private String businessType;
    private String gstNumber;
    private String panNumber;
    @Email private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String bankAccountNumber;
    private String bankIfsc;
    private String description;
}