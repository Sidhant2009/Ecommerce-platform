package com.ecommerce.review.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReviewSummary {
    private Long productId;
    private Double averageRating;
    private Long totalReviews;
    private Long fiveStar;
    private Long fourStar;
    private Long threeStar;
    private Long twoStar;
    private Long oneStar;
}