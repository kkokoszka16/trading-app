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
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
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
class DynamoDbOrderRepositoryIT {

    private static final String ORDERS_TABLE = "orders";
    private static final String ORDER_PREFIX = "ORDER#";
    private static final int DYNAMODB_PORT = 8000;

    @Container
    static GenericContainer<?> dynamoDbContainer = new GenericContainer<>("amazon/dynamodb-local:latest")
            .withExposedPorts(DYNAMODB_PORT);

    private static DynamoDbClient dynamoDbClient;
    private static DynamoDbTable<OrderItemEntity> orderTable;
    private DynamoDbOrderRepository repository;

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

        createOrdersTable();
    }

    @BeforeEach
    void setUp() {
        clearTable();
        repository = new DynamoDbOrderRepository(orderTable, new OrderEntityMapper());
    }

    @Test
    void given_order_when_save_then_persisted_in_dynamodb() {
        // given
        var orderId = new OrderId("test-order-001");
        var items = List.of(
                new OrderItem("AAPL", 10, new BigDecimal("178.50")),
                new OrderItem("MSFT", 5, new BigDecimal("378.90"))
        );
        var order = new Order(orderId, "user-1", items, OrderStatus.ACCEPTED, Instant.now());

        // when
        repository.save(order);

        // then
        var queryConditional = QueryConditional.keyEqualTo(
                Key.builder().partitionValue(ORDER_PREFIX + orderId.value()).build()
        );
        var persisted = orderTable.query(queryConditional).items().stream().toList();

        assertThat(persisted).hasSize(3);
        assertThat(persisted)
                .extracting(OrderItemEntity::getStatus)
                .containsOnly("ACCEPTED");
    }

    @Test
    void given_accepted_order_when_update_status_then_status_changed() {
        // given
        var orderId = new OrderId("test-order-002");
        var items = List.of(new OrderItem("TSLA", 3, new BigDecimal("248.75")));
        var order = new Order(orderId, "user-1", items, OrderStatus.ACCEPTED, Instant.now());
        repository.save(order);

        // when
        repository.updateStatus(orderId, OrderStatus.COMPLETED);

        // then
        var queryConditional = QueryConditional.keyEqualTo(
                Key.builder().partitionValue(ORDER_PREFIX + orderId.value()).build()
        );
        var updated = orderTable.query(queryConditional).items().stream().toList();

        assertThat(updated).isNotEmpty();
        assertThat(updated)
                .extracting(OrderItemEntity::getStatus)
                .containsOnly("COMPLETED");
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
                        .indexName("gsi1")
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
