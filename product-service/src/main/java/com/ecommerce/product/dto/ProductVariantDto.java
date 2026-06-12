package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductVariantDto implements Serializable {
    private Long id;
    private String name;
    private String sku;
    private BigDecimal price;
    private Integer stock;
    private String attributes;
}