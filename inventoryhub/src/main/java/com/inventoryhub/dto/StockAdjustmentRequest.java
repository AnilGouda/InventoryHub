package com.inventoryhub.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockAdjustmentRequest {

    /** Positive to add stock (stock-in), negative to remove stock (stock-out). */
    @NotNull(message = "Change amount is required")
    private Integer change;
}
