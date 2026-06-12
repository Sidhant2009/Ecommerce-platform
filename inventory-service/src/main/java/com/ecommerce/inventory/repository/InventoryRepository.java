package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductId(Long productId);
    Optional<Inventory> findBySku(String sku);
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.lowStockThreshold AND i.isActive = true")
    List<Inventory> findLowStock();
    List<Inventory> findByIsActiveTrue();
}