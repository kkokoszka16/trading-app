package com.example.trading.core.model;

import java.math.BigDecimal;
import java.util.Objects;

public record OrderItem(String symbol, int quantity, BigDecimal priceSnapshot) {

    public OrderItem {
        Objects.requireNonNull(symbol, "Symbol must not be null");
        Objects.requireNonNull(priceSnapshot, "Price snapshot must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }
}
