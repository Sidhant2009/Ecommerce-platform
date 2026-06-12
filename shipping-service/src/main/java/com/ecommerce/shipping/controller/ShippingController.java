package com.ecommerce.shipping.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.shipping.dto.*;
import com.ecommerce.shipping.entity.TrackingEvent;
import com.ecommerce.shipping.service.ShippingServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
public class ShippingController {
    private final ShippingServiceImpl service;

    @PostMapping
    public ResponseEntity<ApiResponse<ShipmentDto>> create(@Valid @RequestBody ShipmentRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.createShipment(req)));
    }

    @GetMapping("/{trackingNumber}")
    public ResponseEntity<ApiResponse<ShipmentDto>> getShipment(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(ApiResponse.success(service.getShipment(trackingNumber)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<ShipmentDto>> getByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(service.getByOrderId(orderId)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<ShipmentDto>>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(service.getByUserId(userId)));
    }

    @PutMapping("/{trackingNumber}/status")
    public ResponseEntity<ApiResponse<ShipmentDto>> updateStatus(
            @PathVariable String trackingNumber, @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success(service.updateStatus(trackingNumber, status)));
    }

    @GetMapping("/{trackingNumber}/tracking")
    public ResponseEntity<ApiResponse<List<TrackingEvent>>> getTracking(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(ApiResponse.success(service.getTrackingEvents(trackingNumber)));
    }
}