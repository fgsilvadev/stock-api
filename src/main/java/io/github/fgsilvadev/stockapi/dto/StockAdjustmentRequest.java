package io.github.fgsilvadev.stockapi.dto;

import jakarta.validation.constraints.NotNull;

public record StockAdjustmentRequest(@NotNull Integer amount) {
}
