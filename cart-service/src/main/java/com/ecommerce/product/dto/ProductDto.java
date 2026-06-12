package com.ecommerce.product.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ProductDto implements Serializable {
    private Long id;
    private String name;
    private String sku;
    private BigDecimal price;
    private Integer stock;
    private Boolean isActive;
    private Boolean isApproved;
}