package com.ecommerce.inventory.service;

import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.entity.*;
import com.ecommerce.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepo;
    private final InventoryLogRepository logRepo;

    @Transactional
    public InventoryDto createOrUpdate(InventoryUpdateRequest req, String userId) {
        Inventory inv = inventoryRepo.findByProductId(req.getProductId())
            .orElse(Inventory.builder().productId(req.getProductId()).build());
        inv.setSku(req.getSku());
        inv.setQuantity(req.getQuantity());
        if (req.getLowStockThreshold() != null) inv.setLowStockThreshold(req.getLowStockThreshold());
        if (req.getWarehouseLocation() != null) inv.setWarehouseLocation(req.getWarehouseLocation());
        if (inv.getLowStockThreshold() == null) inv.setLowStockThreshold(10);
        inv = inventoryRepo.save(inv);
        return toDto(inv);
    }

    public InventoryDto getByProductId(Long productId) {
        return toDto(inventoryRepo.findByProductId(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId)));
    }

    public List<InventoryDto> getAllActive() {
        return inventoryRepo.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    public List<InventoryDto> getLowStock() {
        return inventoryRepo.findLowStock().stream().map(this::toDto).toList();
    }

    @Transactional
    public InventoryDto adjustStock(StockActionRequest req, String userId) {
        Inventory inv = inventoryRepo.findByProductId(req.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
        int prev = inv.getQuantity();
        InventoryAction action = InventoryAction.valueOf(req.getAction());
        switch (action) {
            case STOCK_IN -> inv.setQuantity(prev + req.getQuantity());
            case STOCK_OUT -> {
                if (prev < req.getQuantity()) throw new BadRequestException("Insufficient stock");
                inv.setQuantity(prev - req.getQuantity());
            }
            case RESERVED, RELEASED, ADJUSTMENT, RETURN -> inv.setQuantity(prev + (action == InventoryAction.STOCK_OUT ? -req.getQuantity() : req.getQuantity()));
        }
        inv = inventoryRepo.save(inv);
        logRepo.save(InventoryLog.builder()
            .productId(req.getProductId()).action(action)
            .quantityChange(req.getQuantity()).previousQuantity(prev)
            .newQuantity(inv.getQuantity()).reason(req.getReason())
            .performedBy(userId).timestamp(LocalDateTime.now()).build());
        return toDto(inv);
    }

    public List<InventoryLog> getLogs(Long productId) {
        return logRepo.findByProductIdOrderByTimestampDesc(productId);
    }

    private InventoryDto toDto(Inventory i) {
        boolean low = i.getLowStockThreshold() != null && i.getQuantity() <= i.getLowStockThreshold();
        return InventoryDto.builder()
            .id(i.getId()).productId(i.getProductId()).sku(i.getSku())
            .quantity(i.getQuantity()).lowStockThreshold(i.getLowStockThreshold())
            .warehouseLocation(i.getWarehouseLocation()).isActive(i.getIsActive())
            .isLowStock(low).build();
    }
}