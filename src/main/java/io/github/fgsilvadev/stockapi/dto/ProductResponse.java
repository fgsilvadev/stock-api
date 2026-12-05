package io.github.fgsilvadev.stockapi.dto;

import io.github.fgsilvadev.stockapi.entity.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String sku,
        BigDecimal price,
        Integer quantity
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getSku(),
            product.getPrice(),
            product.getQuantity()
        );
    }
}
