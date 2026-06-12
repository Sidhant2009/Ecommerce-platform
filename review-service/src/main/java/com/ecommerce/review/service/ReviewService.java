package com.ecommerce.review.service;

import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.review.dto.*;
import com.ecommerce.review.entity.*;
import com.ecommerce.review.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepo;
    private final ReviewReplyRepository replyRepo;

    @Transactional
    public ReviewDto createReview(Long userId, ReviewRequest req) {
        Review review = Review.builder()
            .userId(userId).productId(req.getProductId()).orderId(req.getOrderId())
            .rating(req.getRating()).title(req.getTitle()).comment(req.getComment())
            .imageUrl(req.getImageUrl()).isVerifiedPurchase(req.getOrderId() != null)
            .helpfulCount(0).build();
        review = reviewRepo.save(review);
        return toDto(review);
    }

    public Page<ReviewDto> getProductReviews(Long productId, int page, int size) {
        return reviewRepo.findByProductIdAndStatusOrderByCreatedAtDesc(productId, ReviewStatus.APPROVED, PageRequest.of(page, size))
            .map(this::toDto);
    }

    public Page<ReviewDto> getUserReviews(Long userId, int page, int size) {
        return reviewRepo.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size)).map(this::toDto);
    }

    public ReviewSummary getSummary(Long productId) {
        return ReviewSummary.builder()
            .productId(productId)
            .averageRating(reviewRepo.getAverageRating(productId))
            .totalReviews(reviewRepo.countByProductIdAndStatus(productId, ReviewStatus.APPROVED))
            .fiveStar(reviewRepo.countByProductIdAndRatingAndStatus(productId, 5, ReviewStatus.APPROVED))
            .fourStar(reviewRepo.countByProductIdAndRatingAndStatus(productId, 4, ReviewStatus.APPROVED))
            .threeStar(reviewRepo.countByProductIdAndRatingAndStatus(productId, 3, ReviewStatus.APPROVED))
            .twoStar(reviewRepo.countByProductIdAndRatingAndStatus(productId, 2, ReviewStatus.APPROVED))
            .oneStar(reviewRepo.countByProductIdAndRatingAndStatus(productId, 1, ReviewStatus.APPROVED))
            .build();
    }

    @Transactional
    public ReviewDto approveReview(Long reviewId) {
        Review r = reviewRepo.findById(reviewId).orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        r.setStatus(ReviewStatus.APPROVED);
        return toDto(reviewRepo.save(r));
    }

    @Transactional
    public ReviewDto rejectReview(Long reviewId) {
        Review r = reviewRepo.findById(reviewId).orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        r.setStatus(ReviewStatus.REJECTED);
        return toDto(reviewRepo.save(r));
    }

    @Transactional
    public ReviewReply addReply(Long reviewId, Long repliedBy, String replyText) {
        Review r = reviewRepo.findById(reviewId).orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        return replyRepo.save(ReviewReply.builder().review(r).repliedBy(repliedBy).replyText(replyText).build());
    }

    private ReviewDto toDto(Review r) {
        return ReviewDto.builder()
            .id(r.getId()).userId(r.getUserId()).productId(r.getProductId())
            .orderId(r.getOrderId()).rating(r.getRating()).title(r.getTitle())
            .comment(r.getComment()).status(r.getStatus().name())
            .isVerifiedPurchase(r.getIsVerifiedPurchase())
            .helpfulCount(r.getHelpfulCount()).imageUrl(r.getImageUrl())
            .createdAt(r.getCreatedAt()).build();
    }
}