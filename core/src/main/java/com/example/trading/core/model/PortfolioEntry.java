package com.example.trading.core.model;

import java.math.BigDecimal;
import java.util.Objects;

public record PortfolioEntry(String symbol, int totalQuantity, BigDecimal averagePrice) {

    public PortfolioEntry {
        Objects.requireNonNull(symbol, "Symbol must not be null");
        Objects.requireNonNull(averagePrice, "Average price must not be null");
    }
}
