package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductImageDto implements Serializable {
    private Long id;
    private String url;
    private String altText;
    private Boolean isPrimary;
    private Integer sortOrder;
}