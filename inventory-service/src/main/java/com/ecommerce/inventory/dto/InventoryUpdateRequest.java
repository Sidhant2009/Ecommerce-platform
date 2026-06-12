package com.ecommerce.inventory.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryUpdateRequest {
    @NotNull private Long productId;
    private String sku;
    @NotNull private Integer quantity;
    private Integer lowStockThreshold;
    private String warehouseLocation;
    private String reason;
}