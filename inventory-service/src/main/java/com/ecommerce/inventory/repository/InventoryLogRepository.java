package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.entity.InventoryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {
    List<InventoryLog> findByProductIdOrderByTimestampDesc(Long productId);
}