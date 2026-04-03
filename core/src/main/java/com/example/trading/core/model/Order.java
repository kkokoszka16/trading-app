package com.example.trading.core.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record Order(OrderId id, String userId, List<OrderItem> items, OrderStatus status, Instant createdAt) {

    public Order {
        Objects.requireNonNull(id, "Order ID must not be null");
        Objects.requireNonNull(userId, "User ID must not be null");
        Objects.requireNonNull(items, "Items must not be null");
        Objects.requireNonNull(status, "Status must not be null");
        Objects.requireNonNull(createdAt, "Created at must not be null");
        items = List.copyOf(items);
    }
}
