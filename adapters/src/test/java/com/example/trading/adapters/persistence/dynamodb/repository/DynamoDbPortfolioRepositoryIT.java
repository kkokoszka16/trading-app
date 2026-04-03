package com.example.trading.adapters.persistence.dynamodb.repository;

import com.example.trading.adapters.persistence.dynamodb.entity.OrderItemEntity;
import com.example.trading.adapters.persistence.dynamodb.mapper.OrderEntityMapper;
import com.example.trading.core.model.Order;
import com.example.trading.core.model.OrderId;
import com.example.trading.core.model.OrderItem;
import com.example.trading.core.model.OrderStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class DynamoDbPortfolioRepositoryIT {

    private static final String ORDERS_TABLE = "orders";
    private static final String GSI1_INDEX = "gsi1";
    private static final int DYNAMODB_PORT = 8000;

    @Container
    static GenericContainer<?> dynamoDbContainer = new GenericContainer<>("amazon/dynamodb-local:latest")
            .withExposedPorts(DYNAMODB_PORT);

    private static DynamoDbClient dynamoDbClient;
    private static DynamoDbTable<OrderItemEntity> orderTable;
    private static DynamoDbIndex<OrderItemEntity> orderGsi1Index;
    private DynamoDbPortfolioRepository repository;
    private DynamoDbOrderRepository orderRepository;

    @BeforeAll
    static void setupDynamoDb() {
        var endpoint = "http://" + dynamoDbContainer.getHost() + ":" + dynamoDbContainer.getMappedPort(DYNAMODB_PORT);

        dynamoDbClient = DynamoDbClient.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test", "test")
                ))
                .build();

        var enhancedClient = DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();

        orderTable = enhancedClient.table(ORDERS_TABLE, TableSchema.fromBean(OrderItemEntity.class));
        orderGsi1Index = orderTable.index(GSI1_INDEX);

        createOrdersTable();
    }

    @BeforeEach
    void setUp() {
        clearTable();
        var orderEntityMapper = new OrderEntityMapper();
        repository = new DynamoDbPortfolioRepository(orderGsi1Index, orderEntityMapper);
        orderRepository = new DynamoDbOrderRepository(orderTable, orderEntityMapper);
    }

    @Test
    void given_completed_orders_when_find_by_user_then_returns_items() {
        // given
        var completedOrder = new Order(
                new OrderId("order-001"),
                "user-1",
                List.of(
                        new OrderItem("AAPL", 10, new BigDecimal("178.50")),
                        new OrderItem("MSFT", 5, new BigDecimal("378.90"))
                ),
                OrderStatus.ACCEPTED,
                Instant.now()
        );
        orderRepository.save(completedOrder);
        orderRepository.updateStatus(completedOrder.id(), OrderStatus.COMPLETED);

        var acceptedOrder = new Order(
                new OrderId("order-002"),
                "user-1",
                List.of(new OrderItem("TSLA", 3, new BigDecimal("248.75"))),
                OrderStatus.ACCEPTED,
                Instant.now()
        );
        orderRepository.save(acceptedOrder);

        // when
        var result = repository.findCompletedItemsByUserId("user-1");

        // then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(OrderItem::symbol)
                .containsExactlyInAnyOrder("AAPL", "MSFT");
    }

    private static void createOrdersTable() {
        dynamoDbClient.createTable(CreateTableRequest.builder()
                .tableName(ORDERS_TABLE)
                .keySchema(
                        KeySchemaElement.builder().attributeName("pk").keyType(KeyType.HASH).build(),
                        KeySchemaElement.builder().attributeName("sk").keyType(KeyType.RANGE).build()
                )
                .attributeDefinitions(
                        AttributeDefinition.builder().attributeName("pk").attributeType(ScalarAttributeType.S).build(),
                        AttributeDefinition.builder().attributeName("sk").attributeType(ScalarAttributeType.S).build(),
                        AttributeDefinition.builder().attributeName("gsi1pk").attributeType(ScalarAttributeType.S).build(),
                        AttributeDefinition.builder().attributeName("gsi1sk").attributeType(ScalarAttributeType.S).build()
                )
                .globalSecondaryIndexes(GlobalSecondaryIndex.builder()
                        .indexName(GSI1_INDEX)
                        .keySchema(
                                KeySchemaElement.builder().attributeName("gsi1pk").keyType(KeyType.HASH).build(),
                                KeySchemaElement.builder().attributeName("gsi1sk").keyType(KeyType.RANGE).build()
                        )
                        .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .build());
    }

    private void clearTable() {
        orderTable.scan().items().forEach(orderTable::deleteItem);
    }
}
