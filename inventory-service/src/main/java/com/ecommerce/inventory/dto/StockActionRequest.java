package com.ecommerce.inventory.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class StockActionRequest {
    @NotNull private Long productId;
    @NotNull private Integer quantity;
    @NotBlank private String action;
    private String reason;
}