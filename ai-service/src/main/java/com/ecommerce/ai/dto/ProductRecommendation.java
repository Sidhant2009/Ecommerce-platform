package com.ecommerce.ai.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductRecommendation {
    private Long userId;
    private List<RecommendedProduct> products;
    private String reason;
}