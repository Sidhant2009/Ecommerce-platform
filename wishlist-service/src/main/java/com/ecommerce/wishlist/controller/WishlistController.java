package com.ecommerce.wishlist.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.wishlist.dto.*;
import com.ecommerce.wishlist.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
public class WishlistController {
    private final WishlistService service;

    @PostMapping
    public ResponseEntity<ApiResponse<WishlistDto>> add(
            @RequestHeader("X-User-Id") Long userId, @Valid @RequestBody WishlistRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.addToWishlist(userId, req)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WishlistDto>>> getWishlist(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success(service.getWishlist(userId)));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> remove(
            @RequestHeader("X-User-Id") Long userId, @PathVariable Long productId) {
        service.removeFromWishlist(userId, productId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<ApiResponse<Boolean>> check(
            @RequestHeader("X-User-Id") Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(service.isInWishlist(userId, productId)));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<Void>> clear(@RequestHeader("X-User-Id") Long userId) {
        service.clearWishlist(userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}