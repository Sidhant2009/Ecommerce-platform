package com.ecommerce.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CategoryRequest {
    @NotBlank private String name;
    @Size(max = 500) private String description;
    private Long parentId;
    private String imageUrl;
    private Boolean isActive;
    private Integer sortOrder;
}