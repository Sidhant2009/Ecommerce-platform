package com.ecommerce.product.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductRequest {
    @NotBlank private String name;
    private String description;
    @Size(max = 500) private String shortDescription;
    private String brand;
    @NotNull private Long categoryId;
    @NotNull @DecimalMin("0.01") private BigDecimal price;
    private BigDecimal comparePrice;
    private BigDecimal costPrice;
    @NotNull @Min(0) private Integer stock;
    @NotBlank private String sku;
    private BigDecimal weight;
    private String dimensions;
    private String metaTitle;
    private String metaDescription;
    private String tags;
    private List<VariantRequest> variants;
    private List<ImageRequest> images;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class VariantRequest {
        @NotBlank private String name;
        @NotBlank private String sku;
        @NotNull @DecimalMin("0.01") private BigDecimal price;
        @NotNull @Min(0) private Integer stock;
        private String attributes;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ImageRequest {
        @NotBlank private String url;
        private String altText;
        private Boolean isPrimary;
        private Integer sortOrder;
    }
}