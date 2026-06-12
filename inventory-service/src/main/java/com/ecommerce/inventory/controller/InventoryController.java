package com.ecommerce.inventory.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.entity.InventoryLog;
import com.ecommerce.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService service;

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryDto>> createOrUpdate(
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "system") String userId,
            @Valid @RequestBody InventoryUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.createOrUpdate(req, userId)));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<InventoryDto>> getByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(service.getByProductId(productId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllActive()));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryDto>>> getLowStock() {
        return ResponseEntity.ok(ApiResponse.success(service.getLowStock()));
    }

    @PostMapping("/adjust")
    public ResponseEntity<ApiResponse<InventoryDto>> adjustStock(
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "system") String userId,
            @Valid @RequestBody StockActionRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.adjustStock(req, userId)));
    }

    @GetMapping("/logs/{productId}")
    public ResponseEntity<ApiResponse<List<InventoryLog>>> getLogs(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(service.getLogs(productId)));
    }
}