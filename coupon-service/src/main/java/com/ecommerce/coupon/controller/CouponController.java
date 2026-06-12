package com.ecommerce.coupon.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.coupon.dto.*;
import com.ecommerce.coupon.service.CouponServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {
    private final CouponServiceImpl service;

    @PostMapping
    public ResponseEntity<ApiResponse<CouponDto>> create(
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "admin") String userId,
            @Valid @RequestBody CouponRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.createCoupon(req, userId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CouponDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllCoupons()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<CouponDto>>> getActive() {
        return ResponseEntity.ok(ApiResponse.success(service.getActiveCoupons()));
    }

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> apply(@Valid @RequestBody ApplyCouponRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.applyCoupon(req)));
    }

    @PostMapping("/record-usage")
    public ResponseEntity<ApiResponse<Void>> recordUsage(
            @RequestParam String code, @RequestParam Long userId,
            @RequestParam Long orderId, @RequestParam BigDecimal discount) {
        service.recordUsage(code, userId, orderId, discount);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PutMapping("/{code}/deactivate")
    public ResponseEntity<ApiResponse<CouponDto>> deactivate(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success(service.deactivateCoupon(code)));
    }
}