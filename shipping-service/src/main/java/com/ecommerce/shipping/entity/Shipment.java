package com.ecommerce.shipping.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Shipment extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String trackingNumber;
    @Column(nullable = false)
    private Long orderId;
    private Long userId;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ShipmentStatus status = ShipmentStatus.PENDING;
    private String carrier;
    private String serviceType;
    private BigDecimal shippingCost;
    private BigDecimal weight;
    private String originAddress;
    private String destinationAddress;
    private LocalDate estimatedDelivery;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    private String specialInstructions;
}