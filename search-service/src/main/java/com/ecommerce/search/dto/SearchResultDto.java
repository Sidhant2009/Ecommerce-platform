package com.ecommerce.search.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SearchResultDto {
    private Long productId;
    private String name;
    private String description;
    private String brand;
    private String category;
    private BigDecimal price;
    private Double rating;
    private String imageUrl;
}