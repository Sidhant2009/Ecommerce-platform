package com.ecommerce.review.repository;

import com.ecommerce.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, com.ecommerce.review.entity.ReviewStatus status, Pageable pageable);
    Page<Review> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId AND r.status = 'APPROVED'")
    Double getAverageRating(Long productId);
    long countByProductIdAndStatus(Long productId, com.ecommerce.review.entity.ReviewStatus status);
    long countByProductIdAndRatingAndStatus(Long productId, int rating, com.ecommerce.review.entity.ReviewStatus status);
}