package com.example.trading.core.model;

import java.math.BigDecimal;
import java.util.Objects;

public record Asset(String symbol, String name, BigDecimal price) {

    public Asset {
        Objects.requireNonNull(symbol, "Symbol must not be null");
        Objects.requireNonNull(name, "Name must not be null");
        Objects.requireNonNull(price, "Price must not be null");
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
    }
}
