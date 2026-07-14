package com.inventoryhub.service;

import com.inventoryhub.dto.InventoryCreateRequest;
import com.inventoryhub.dto.InventoryItemDto;
import com.inventoryhub.entity.InventoryItem;
import com.inventoryhub.entity.Product;
import com.inventoryhub.entity.Warehouse;
import com.inventoryhub.exception.DuplicateResourceException;
import com.inventoryhub.exception.InsufficientStockException;
import com.inventoryhub.exception.ResourceNotFoundException;
import com.inventoryhub.repository.InventoryItemRepository;
import com.inventoryhub.repository.ProductRepository;
import com.inventoryhub.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public List<InventoryItemDto> getAll() {
        return inventoryItemRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public InventoryItemDto getById(Long id) {
        return toDto(findEntity(id));
    }

    public List<InventoryItemDto> getByWarehouse(Long warehouseId) {
        return inventoryItemRepository.findByWarehouseId(warehouseId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<InventoryItemDto> getLowStock() {
        return inventoryItemRepository.findLowStockItems().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<InventoryItemDto> getLowStockByWarehouse(Long warehouseId) {
        return inventoryItemRepository.findLowStockItemsByWarehouse(warehouseId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryItemDto create(InventoryCreateRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + request.getProductId()));

        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Warehouse not found with id: " + request.getWarehouseId()));

        if (inventoryItemRepository.existsByProductIdAndWarehouseId(product.getId(), warehouse.getId())) {
            throw new DuplicateResourceException(
                    "This product already has an inventory record in this warehouse. Use the stock adjustment endpoint instead.");
        }

        InventoryItem item = InventoryItem.builder()
                .product(product)
                .warehouse(warehouse)
                .quantity(request.getQuantity())
                .reorderLevel(request.getReorderLevel() != null ? request.getReorderLevel() : 10)
                .build();

        return toDto(inventoryItemRepository.save(item));
    }

    /**
     * Applies a positive (stock-in) or negative (stock-out) change to an inventory item's quantity.
     * Throws if the change would bring quantity below zero.
     */
    @Transactional
    public InventoryItemDto adjustStock(Long id, int change) {
        InventoryItem item = findEntity(id);

        int newQuantity = item.getQuantity() + change;
        if (newQuantity < 0) {
            throw new InsufficientStockException(
                    "Cannot reduce stock below zero. Current: " + item.getQuantity() + ", requested change: " + change);
        }

        item.setQuantity(newQuantity);
        return toDto(inventoryItemRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        InventoryItem item = findEntity(id);
        inventoryItemRepository.delete(item);
    }

    private InventoryItem findEntity(Long id) {
        return inventoryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with id: " + id));
    }

    private InventoryItemDto toDto(InventoryItem item) {
        return InventoryItemDto.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productSku(item.getProduct().getSku())
                .productName(item.getProduct().getName())
                .warehouseId(item.getWarehouse().getId())
                .warehouseCode(item.getWarehouse().getCode())
                .quantity(item.getQuantity())
                .reorderLevel(item.getReorderLevel())
                .lowStock(item.getQuantity() <= item.getReorderLevel())
                .lastUpdated(item.getLastUpdated())
                .build();
    }
}
