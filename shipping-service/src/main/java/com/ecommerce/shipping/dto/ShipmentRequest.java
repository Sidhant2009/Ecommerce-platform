package com.ecommerce.shipping.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ShipmentRequest {
    @NotNull private Long orderId;
    private Long userId;
    private String carrier;
    private String serviceType;
    private BigDecimal shippingCost;
    private BigDecimal weight;
    @NotBlank private String originAddress;
    @NotBlank private String destinationAddress;
    private String specialInstructions;
}