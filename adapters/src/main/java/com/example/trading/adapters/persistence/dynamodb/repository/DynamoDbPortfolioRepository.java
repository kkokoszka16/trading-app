package com.example.trading.adapters.persistence.dynamodb.repository;

import com.example.trading.adapters.persistence.dynamodb.entity.OrderItemEntity;
import com.example.trading.adapters.persistence.dynamodb.mapper.OrderEntityMapper;
import com.example.trading.core.model.OrderItem;
import com.example.trading.usecases.spi.PortfolioSpiPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DynamoDbPortfolioRepository implements PortfolioSpiPort {

    private static final String USER_PREFIX = "USER#";
    private static final String STATUS_COMPLETED_PREFIX = "STATUS#COMPLETED";
    private static final String ENTITY_TYPE_ITEM = "ORDER_ITEM";

    private final DynamoDbIndex<OrderItemEntity> orderGsi1Index;

    private final OrderEntityMapper orderEntityMapper;

    @Override
    public List<OrderItem> findCompletedItemsByUserId(String userId) {
        var queryConditional = QueryConditional.sortBeginsWith(
                Key.builder()
                        .partitionValue(USER_PREFIX + userId)
                        .sortValue(STATUS_COMPLETED_PREFIX)
                        .build()
        );

        return orderGsi1Index.query(queryConditional)
                .stream()
                .flatMap(page -> page.items().stream())
                .filter(entity -> ENTITY_TYPE_ITEM.equals(entity.getEntityType()))
                .map(orderEntityMapper::toOrderItem)
                .toList();
    }
}
