package com.ecommerce.review.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReviewRequest {
    @NotNull private Long productId;
    private Long orderId;
    @NotNull @Min(1) @Max(5) private Integer rating;
    private String title;
    private String comment;
    private String imageUrl;
}