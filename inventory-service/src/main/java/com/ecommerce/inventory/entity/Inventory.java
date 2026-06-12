package com.ecommerce.inventory.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Inventory extends BaseEntity {
    @Column(nullable = false, unique = true)
    private Long productId;
    private String sku;
    @Column(nullable = false)
    private Integer quantity;
    private Integer lowStockThreshold;
    private String warehouseLocation;
    @Builder.Default
    private Boolean isActive = true;
}