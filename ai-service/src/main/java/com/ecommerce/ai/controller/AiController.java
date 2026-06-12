package com.ecommerce.ai.controller;

import com.ecommerce.ai.dto.*;
import com.ecommerce.ai.service.AiServiceImpl;
import com.ecommerce.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {
    private final AiServiceImpl service;

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@Valid @RequestBody ChatRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.chat(req)));
    }

    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<ApiResponse<ProductRecommendation>> recommend(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(service.getRecommendations(userId)));
    }

    @PostMapping("/generate-description")
    public ResponseEntity<ApiResponse<GeneratedContent>> generateDescription(@RequestBody ProductDescriptionRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.generateProductDescription(req)));
    }

    @GetMapping("/review-summary/{productId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reviewSummary(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(service.getReviewSummary(productId)));
    }

    @GetMapping("/seller-insights/{sellerId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sellerInsights(@PathVariable Long sellerId) {
        return ResponseEntity.ok(ApiResponse.success(service.getSellerInsights(sellerId)));
    }
}