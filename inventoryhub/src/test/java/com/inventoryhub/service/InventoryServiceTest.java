package com.inventoryhub.service;

import com.inventoryhub.dto.InventoryCreateRequest;
import com.inventoryhub.dto.InventoryItemDto;
import com.inventoryhub.entity.Product;
import com.inventoryhub.entity.Warehouse;
import com.inventoryhub.exception.InsufficientStockException;
import com.inventoryhub.repository.ProductRepository;
import com.inventoryhub.repository.WarehouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class InventoryServiceTest {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    private Long productId;
    private Long warehouseId;

    @BeforeEach
    void setUp() {
        Product product = productRepository.save(Product.builder()
                .sku("TEST-SKU-1")
                .name("Test Widget")
                .unitPrice(BigDecimal.valueOf(9.99))
                .build());
        productId = product.getId();

        Warehouse warehouse = warehouseRepository.save(Warehouse.builder()
                .code("WH-TEST")
                .name("Test Warehouse")
                .build());
        warehouseId = warehouse.getId();
    }

    @Test
    void createsInventoryItemWithGivenQuantity() {
        InventoryCreateRequest request = new InventoryCreateRequest();
        request.setProductId(productId);
        request.setWarehouseId(warehouseId);
        request.setQuantity(50);
        request.setReorderLevel(5);

        InventoryItemDto created = inventoryService.create(request);

        assertEquals(50, created.getQuantity());
        assertFalse(created.isLowStock());
    }

    @Test
    void adjustStockIncreasesQuantity() {
        InventoryCreateRequest request = new InventoryCreateRequest();
        request.setProductId(productId);
        request.setWarehouseId(warehouseId);
        request.setQuantity(10);
        request.setReorderLevel(5);
        InventoryItemDto created = inventoryService.create(request);

        InventoryItemDto updated = inventoryService.adjustStock(created.getId(), 15);

        assertEquals(25, updated.getQuantity());
    }

    @Test
    void adjustStockBelowZeroThrows() {
        InventoryCreateRequest request = new InventoryCreateRequest();
        request.setProductId(productId);
        request.setWarehouseId(warehouseId);
        request.setQuantity(5);
        request.setReorderLevel(2);
        InventoryItemDto created = inventoryService.create(request);

        assertThrows(InsufficientStockException.class,
                () -> inventoryService.adjustStock(created.getId(), -10));
    }

    @Test
    void flagsLowStockWhenQuantityAtOrBelowReorderLevel() {
        InventoryCreateRequest request = new InventoryCreateRequest();
        request.setProductId(productId);
        request.setWarehouseId(warehouseId);
        request.setQuantity(10);
        request.setReorderLevel(10);
        InventoryItemDto created = inventoryService.create(request);

        assertTrue(created.isLowStock());
    }
}
