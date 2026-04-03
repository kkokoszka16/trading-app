package com.example.trading.usecases.model;

import java.util.List;
import java.util.Objects;

public record PlaceOrderCommand(String userId, List<OrderItemCommand> items) {

    public PlaceOrderCommand {
        Objects.requireNonNull(userId, "User ID must not be null");
        Objects.requireNonNull(items, "Items must not be null");
        items = List.copyOf(items);
    }
}
