package com.ecommerce.review.entity;

import com.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "productId", "orderId"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Review extends BaseEntity {
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private Long productId;
    private Long orderId;
    @Column(nullable = false)
    private Integer rating;
    @Column(length = 2000)
    private String title;
    @Column(length = 5000)
    private String comment;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReviewStatus status = ReviewStatus.PENDING;
    private Boolean isVerifiedPurchase;
    private Integer helpfulCount;
    private String imageUrl;
}