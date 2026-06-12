package com.ecommerce.inventory.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryDto {
    private Long id;
    private Long productId;
    private String sku;
    private Integer quantity;
    private Integer lowStockThreshold;
    private String warehouseLocation;
    private Boolean isActive;
    private Boolean isLowStock;
}