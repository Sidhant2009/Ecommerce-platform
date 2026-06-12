package com.ecommerce.shipping.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ShipmentDto {
    private Long id;
    private String trackingNumber;
    private Long orderId;
    private String status;
    private String carrier;
    private String serviceType;
    private BigDecimal shippingCost;
    private String originAddress;
    private String destinationAddress;
    private LocalDate estimatedDelivery;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
}