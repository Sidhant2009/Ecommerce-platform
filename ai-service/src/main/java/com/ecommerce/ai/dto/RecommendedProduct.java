package com.ecommerce.ai.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RecommendedProduct {
    private Long productId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private Double score;
}