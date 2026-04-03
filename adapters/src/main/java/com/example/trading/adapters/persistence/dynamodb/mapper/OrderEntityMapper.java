package com.example.trading.adapters.persistence.dynamodb.mapper;

import com.example.trading.adapters.persistence.dynamodb.entity.OrderItemEntity;
import com.example.trading.core.model.Order;
import com.example.trading.core.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class OrderEntityMapper {

    private static final String ORDER_PREFIX = "ORDER#";
    private static final String METADATA_SK = "METADATA";
    private static final String ITEM_PREFIX = "ITEM#";
    private static final String USER_PREFIX = "USER#";
    private static final String STATUS_PREFIX = "STATUS#";
    private static final String ENTITY_TYPE_METADATA = "ORDER_METADATA";
    private static final String ENTITY_TYPE_ITEM = "ORDER_ITEM";

    public List<OrderItemEntity> toEntities(Order order) {
        var entities = new ArrayList<OrderItemEntity>();

        entities.add(buildMetadataEntity(order));

        for (var item : order.items()) {
            entities.add(buildItemEntity(order, item));
        }

        return entities;
    }

    public OrderItem toOrderItem(OrderItemEntity entity) {
        return new OrderItem(
                entity.getSymbol(),
                entity.getQuantity(),
                entity.getPriceSnapshot()
        );
    }

    private OrderItemEntity buildMetadataEntity(Order order) {
        var orderId = order.id().value();

        return OrderItemEntity.builder()
                .pk(ORDER_PREFIX + orderId)
                .sk(METADATA_SK)
                .userId(order.userId())
                .status(order.status().name())
                .orderId(orderId)
                .itemsCount(order.items().size())
                .createdAt(order.createdAt().toString())
                .entityType(ENTITY_TYPE_METADATA)
                .gsi1pk(USER_PREFIX + order.userId())
                .gsi1sk(STATUS_PREFIX + order.status().name() + "#ORDER#" + orderId + "#METADATA")
                .build();
    }

    private OrderItemEntity buildItemEntity(Order order, OrderItem item) {
        var orderId = order.id().value();

        return OrderItemEntity.builder()
                .pk(ORDER_PREFIX + orderId)
                .sk(ITEM_PREFIX + item.symbol())
                .userId(order.userId())
                .symbol(item.symbol())
                .quantity(item.quantity())
                .priceSnapshot(item.priceSnapshot())
                .status(order.status().name())
                .orderId(orderId)
                .createdAt(order.createdAt().toString())
                .entityType(ENTITY_TYPE_ITEM)
                .gsi1pk(USER_PREFIX + order.userId())
                .gsi1sk(STATUS_PREFIX + order.status().name() + "#ORDER#" + orderId + "#ITEM#" + item.symbol())
                .build();
    }
}
