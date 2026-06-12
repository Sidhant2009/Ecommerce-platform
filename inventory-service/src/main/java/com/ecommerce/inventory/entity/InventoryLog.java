package com.ecommerce.inventory.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryLog extends BaseEntity {
    private Long productId;
    @Enumerated(EnumType.STRING)
    private InventoryAction action;
    private Integer quantityChange;
    private Integer previousQuantity;
    private Integer newQuantity;
    private String reason;
    private String performedBy;
    private LocalDateTime timestamp;
}