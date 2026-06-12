package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductDto implements Serializable {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String shortDescription;
    private String brand;
    private Long categoryId;
    private String categoryName;
    private Long sellerId;
    private BigDecimal price;
    private BigDecimal comparePrice;
    private Boolean isActive;
    private Boolean isApproved;
    private Integer stock;
    private String sku;
    private BigDecimal weight;
    private String dimensions;
    private String metaTitle;
    private String metaDescription;
    private String tags;
    private List<ProductVariantDto> variants;
    private List<ProductImageDto> images;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}