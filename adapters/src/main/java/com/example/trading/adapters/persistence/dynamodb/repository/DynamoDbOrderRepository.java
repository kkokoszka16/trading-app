package com.example.trading.adapters.persistence.dynamodb.repository;

import com.example.trading.adapters.persistence.dynamodb.entity.OrderItemEntity;
import com.example.trading.adapters.persistence.dynamodb.mapper.OrderEntityMapper;
import com.example.trading.core.model.Order;
import com.example.trading.core.model.OrderId;
import com.example.trading.core.model.OrderStatus;
import com.example.trading.usecases.spi.OrderSpiPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

@Repository
@RequiredArgsConstructor
public class DynamoDbOrderRepository implements OrderSpiPort {

    private static final String ORDER_PREFIX = "ORDER#";
    private static final String STATUS_PREFIX = "STATUS#";

    private final DynamoDbTable<OrderItemEntity> orderTable;

    private final OrderEntityMapper orderEntityMapper;

    @Override
    public void save(Order order) {
        var entities = orderEntityMapper.toEntities(order);
        entities.forEach(orderTable::putItem);
    }

    @Override
    public void updateStatus(OrderId id, OrderStatus status) {
        var partitionKey = ORDER_PREFIX + id.value();

        var queryConditional = QueryConditional.keyEqualTo(
                Key.builder()
                        .partitionValue(partitionKey)
                        .build()
        );

        var items = orderTable.query(queryConditional).items().stream().toList();

        for (var item : items) {
            updateItemStatus(item, status);
            orderTable.putItem(item);
        }
    }

    private void updateItemStatus(OrderItemEntity item, OrderStatus status) {
        var oldGsi1sk = item.getGsi1sk();

        if (oldGsi1sk != null) {
            var newGsi1sk = oldGsi1sk.replace(
                    STATUS_PREFIX + item.getStatus(),
                    STATUS_PREFIX + status.name()
            );
            item.setGsi1sk(newGsi1sk);
        }

        item.setStatus(status.name());
    }
}
