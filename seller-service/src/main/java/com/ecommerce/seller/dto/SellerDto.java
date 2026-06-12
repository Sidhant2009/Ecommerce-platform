package com.ecommerce.seller.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SellerDto {
    private Long id;
    private Long userId;
    private String businessName;
    private String businessType;
    private String gstNumber;
    private String status;
    private String email;
    private String phone;
    private String city;
    private String state;
    private BigDecimal commissionRate;
    private Double rating;
}