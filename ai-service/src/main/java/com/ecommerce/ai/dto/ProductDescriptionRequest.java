package com.ecommerce.ai.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductDescriptionRequest {
    private String productName;
    private String category;
    private String features;
}