package com.example.trading;

import com.example.trading.adapters.persistence.dynamodb.entity.AssetEntity;
import com.example.trading.adapters.persistence.dynamodb.entity.OrderItemEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String ASSETS_TABLE = "assets";
    private static final String ORDERS_TABLE = "orders";

    private final DynamoDbClient dynamoDbClient;
    private final DynamoDbTable<AssetEntity> assetTable;
    private final DynamoDbTable<OrderItemEntity> orderTable;

    public DataInitializer(DynamoDbClient dynamoDbClient,
                           DynamoDbTable<AssetEntity> assetTable,
                           DynamoDbTable<OrderItemEntity> orderTable) {
        this.dynamoDbClient = dynamoDbClient;
        this.assetTable = assetTable;
        this.orderTable = orderTable;
    }

    @Override
    public void run(String... args) {
        createAssetsTableIfNotExists();
        createOrdersTableIfNotExists();
        seedAssetsIfEmpty();
    }

    private void createAssetsTableIfNotExists() {
        if (tableExists(ASSETS_TABLE)) {
            return;
        }

        var request = CreateTableRequest.builder()
                .tableName(ASSETS_TABLE)
                .keySchema(KeySchemaElement.builder()
                        .attributeName("symbol")
                        .keyType(KeyType.HASH)
                        .build())
                .attributeDefinitions(AttributeDefinition.builder()
                        .attributeName("symbol")
                        .attributeType(ScalarAttributeType.S)
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .build();

        dynamoDbClient.createTable(request);
        log.info("Created DynamoDB table: {}", ASSETS_TABLE);
    }

    private void createOrdersTableIfNotExists() {
        if (tableExists(ORDERS_TABLE)) {
            return;
        }

        var request = CreateTableRequest.builder()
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
                .build();

        dynamoDbClient.createTable(request);
        log.info("Created DynamoDB table: {}", ORDERS_TABLE);
    }

    private boolean tableExists(String tableName) {
        try {
            dynamoDbClient.describeTable(r -> r.tableName(tableName));
            return true;
        } catch (ResourceNotFoundException ignored) {
            return false;
        }
    }

    private void seedAssetsIfEmpty() {
        var existingAssets = assetTable.scan().items().stream().toList();

        if (!existingAssets.isEmpty()) {
            log.info("Assets table already seeded with {} items", existingAssets.size());
            return;
        }

        var defaultAssets = createDefaultAssets();
        defaultAssets.forEach(assetTable::putItem);
        log.info("Seeded {} default assets", defaultAssets.size());
    }

    private List<AssetEntity> createDefaultAssets() {
        return List.of(
                AssetEntity.builder().symbol("AAPL").name("Apple Inc.").price(new BigDecimal("178.50")).build(),
                AssetEntity.builder().symbol("MSFT").name("Microsoft Corporation").price(new BigDecimal("378.90")).build(),
                AssetEntity.builder().symbol("TSLA").name("Tesla Inc.").price(new BigDecimal("248.75")).build(),
                AssetEntity.builder().symbol("GOOGL").name("Alphabet Inc.").price(new BigDecimal("140.00")).build()
        );
    }
}
