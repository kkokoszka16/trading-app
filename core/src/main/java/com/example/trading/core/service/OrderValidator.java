package com.example.trading.core.service;

import com.example.trading.core.exception.DuplicateSymbolException;
import com.example.trading.core.exception.InvalidOrderException;

import java.util.HashSet;
import java.util.List;

public class OrderValidator {

    private static final int MAX_ITEMS = 300;

    public void validate(List<OrderValidationItem> items) {
        validateNotEmpty(items);
        validateSize(items);
        validateQuantities(items);
        validateNoDuplicates(items);
    }

    private void validateNotEmpty(List<OrderValidationItem> items) {
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item");
        }
    }

    private void validateSize(List<OrderValidationItem> items) {
        if (items.size() > MAX_ITEMS) {
            throw new InvalidOrderException("Order cannot contain more than " + MAX_ITEMS + " items");
        }
    }

    private void validateQuantities(List<OrderValidationItem> items) {
        for (var item : items) {
            if (item.quantity() <= 0) {
                throw new InvalidOrderException("Quantity must be positive for symbol: " + item.symbol());
            }
        }
    }

    private void validateNoDuplicates(List<OrderValidationItem> items) {
        var seen = new HashSet<String>();
        for (var item : items) {
            if (!seen.add(item.symbol())) {
                throw new DuplicateSymbolException(item.symbol());
            }
        }
    }

    public record OrderValidationItem(String symbol, int quantity) {}
}
