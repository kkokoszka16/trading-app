package com.example.trading.core.service;

import com.example.trading.core.model.OrderItem;
import com.example.trading.core.model.PortfolioEntry;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PortfolioCalculator {

    private static final int PRICE_SCALE = 2;

    public List<PortfolioEntry> calculate(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }

        return items.stream()
                .collect(Collectors.groupingBy(OrderItem::symbol))
                .entrySet()
                .stream()
                .map(this::toPortfolioEntry)
                .toList();
    }

    private PortfolioEntry toPortfolioEntry(Map.Entry<String, List<OrderItem>> entry) {
        var symbol = entry.getKey();
        var symbolItems = entry.getValue();

        var totalQuantity = symbolItems.stream()
                .mapToInt(OrderItem::quantity)
                .sum();

        var totalCost = symbolItems.stream()
                .map(item -> item.priceSnapshot().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var averagePrice = totalCost.divide(BigDecimal.valueOf(totalQuantity), PRICE_SCALE, RoundingMode.HALF_UP);

        return new PortfolioEntry(symbol, totalQuantity, averagePrice);
    }
}
