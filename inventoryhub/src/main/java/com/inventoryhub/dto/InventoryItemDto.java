package com.inventoryhub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class InventoryItemDto {
    private Long id;
    private Long productId;
    private String productSku;
    private String productName;
    private Long warehouseId;
    private String warehouseCode;
    private Integer quantity;
    private Integer reorderLevel;
    private boolean lowStock;
    private LocalDateTime lastUpdated;
}
