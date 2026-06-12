package com.ecommerce.ai.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class GeneratedContent {
    private String description;
    private String seoTitle;
    private String seoDescription;
    private String tags;
}