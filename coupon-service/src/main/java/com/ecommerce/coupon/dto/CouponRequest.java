package com.ecommerce.coupon.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CouponRequest {
    @NotBlank private String code;
    private String description;
    @NotBlank private String type;
    @NotNull private BigDecimal discountValue;
    private BigDecimal minimumOrderAmount;
    private BigDecimal maximumDiscount;
    private Integer usageLimit;
    private String applicableCategory;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
}