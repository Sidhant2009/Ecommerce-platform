package com.ecommerce.review.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.review.dto.*;
import com.ecommerce.review.entity.ReviewReply;
import com.ecommerce.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService service;

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewDto>> create(
            @RequestHeader("X-User-Id") Long userId, @Valid @RequestBody ReviewRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.createReview(userId, req)));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<Page<ReviewDto>>> getByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getProductReviews(productId, page, size)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Page<ReviewDto>>> getByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.getUserReviews(userId, page, size)));
    }

    @GetMapping("/product/{productId}/summary")
    public ResponseEntity<ApiResponse<ReviewSummary>> getSummary(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(service.getSummary(productId)));
    }

    @PutMapping("/{reviewId}/approve")
    public ResponseEntity<ApiResponse<ReviewDto>> approve(@PathVariable Long reviewId) {
        return ResponseEntity.ok(ApiResponse.success(service.approveReview(reviewId)));
    }

    @PutMapping("/{reviewId}/reject")
    public ResponseEntity<ApiResponse<ReviewDto>> reject(@PathVariable Long reviewId) {
        return ResponseEntity.ok(ApiResponse.success(service.rejectReview(reviewId)));
    }

    @PostMapping("/{reviewId}/reply")
    public ResponseEntity<ApiResponse<ReviewReply>> reply(
            @PathVariable Long reviewId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam String text) {
        return ResponseEntity.ok(ApiResponse.success(service.addReply(reviewId, userId, text)));
    }
}