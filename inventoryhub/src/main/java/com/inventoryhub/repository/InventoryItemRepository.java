package com.inventoryhub.repository;

import com.inventoryhub.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    List<InventoryItem> findByWarehouseId(Long warehouseId);

    Optional<InventoryItem> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    boolean existsByProductIdAndWarehouseId(Long productId, Long warehouseId);

    @Query("SELECT i FROM InventoryItem i WHERE i.quantity <= i.reorderLevel")
    List<InventoryItem> findLowStockItems();

    @Query("SELECT i FROM InventoryItem i WHERE i.warehouse.id = :warehouseId AND i.quantity <= i.reorderLevel")
    List<InventoryItem> findLowStockItemsByWarehouse(Long warehouseId);
}
