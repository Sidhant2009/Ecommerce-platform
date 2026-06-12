package com.ecommerce.seller.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.seller.dto.*;
import com.ecommerce.seller.service.SellerServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sellers")
@RequiredArgsConstructor
public class SellerController {
    private final SellerServiceImpl service;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<SellerDto>> register(
            @RequestHeader("X-User-Id") Long userId, @Valid @RequestBody SellerRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.registerSeller(userId, req)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<SellerDto>> getMyProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success(service.getSeller(userId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SellerDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllSellers()));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<SellerDto>>> getPending() {
        return ResponseEntity.ok(ApiResponse.success(service.getPendingSellers()));
    }

    @PutMapping("/{sellerId}/approve")
    public ResponseEntity<ApiResponse<SellerDto>> approve(
            @PathVariable Long sellerId, @RequestHeader("X-User-Id") String reviewer) {
        return ResponseEntity.ok(ApiResponse.success(service.approveSeller(sellerId, reviewer)));
    }

    @PutMapping("/{sellerId}/reject")
    public ResponseEntity<ApiResponse<SellerDto>> reject(
            @PathVariable Long sellerId, @RequestParam String reason) {
        return ResponseEntity.ok(ApiResponse.success(service.rejectSeller(sellerId, reason)));
    }

    @PutMapping("/{sellerId}/suspend")
    public ResponseEntity<ApiResponse<SellerDto>> suspend(@PathVariable Long sellerId) {
        return ResponseEntity.ok(ApiResponse.success(service.suspendSeller(sellerId)));
    }
}