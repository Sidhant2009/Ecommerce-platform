package com.ecommerce.coupon.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplyCouponRequest {
    @NotBlank private String code;
    @NotNull private Long userId;
    @NotNull private BigDecimal orderAmount;
    private String category;
}