package com.ecommerce.review.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReviewDto {
    private Long id;
    private Long userId;
    private Long productId;
    private Long orderId;
    private Integer rating;
    private String title;
    private String comment;
    private String status;
    private Boolean isVerifiedPurchase;
    private Integer helpfulCount;
    private String imageUrl;
    private LocalDateTime createdAt;
}