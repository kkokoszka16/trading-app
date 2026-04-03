package com.example.trading.adapters.persistence.dynamodb.repository;

import com.example.trading.adapters.persistence.dynamodb.entity.AssetEntity;
import com.example.trading.adapters.persistence.dynamodb.mapper.AssetEntityMapper;
import com.example.trading.core.model.Asset;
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
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class DynamoDbAssetRepositoryIT {

    private static final String ASSETS_TABLE = "assets";
    private static final int DYNAMODB_PORT = 8000;

    @Container
    static GenericContainer<?> dynamoDbContainer = new GenericContainer<>("amazon/dynamodb-local:latest")
            .withExposedPorts(DYNAMODB_PORT);

    private static DynamoDbClient dynamoDbClient;
    private static DynamoDbTable<AssetEntity> assetTable;
    private DynamoDbAssetRepository repository;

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

        assetTable = enhancedClient.table(ASSETS_TABLE, TableSchema.fromBean(AssetEntity.class));

        createAssetsTable();
    }

    @BeforeEach
    void setUp() {
        clearTable();
        repository = new DynamoDbAssetRepository(assetTable, new AssetEntityMapper());
    }

    @Test
    void given_seeded_assets_when_find_all_then_returns_all() {
        // given
        seedAsset("AAPL", "Apple Inc.", new BigDecimal("178.50"));
        seedAsset("MSFT", "Microsoft Corporation", new BigDecimal("378.90"));
        seedAsset("TSLA", "Tesla Inc.", new BigDecimal("248.75"));

        // when
        var result = repository.findAll();

        // then
        assertThat(result).hasSize(3);
        assertThat(result)
                .extracting(Asset::symbol)
                .containsExactlyInAnyOrder("AAPL", "MSFT", "TSLA");
    }

    @Test
    void given_existing_asset_when_find_by_symbol_then_returns_asset() {
        // given
        seedAsset("AAPL", "Apple Inc.", new BigDecimal("178.50"));

        // when
        Optional<Asset> result = repository.findBySymbol("AAPL");

        // then
        assertThat(result).isPresent();
        assertThat(result.get().symbol()).isEqualTo("AAPL");
        assertThat(result.get().name()).isEqualTo("Apple Inc.");
        assertThat(result.get().price()).isEqualByComparingTo(new BigDecimal("178.50"));
    }

    @Test
    void given_nonexistent_symbol_when_find_by_symbol_then_returns_empty() {
        // given
        seedAsset("AAPL", "Apple Inc.", new BigDecimal("178.50"));

        // when
        Optional<Asset> result = repository.findBySymbol("GOOG");

        // then
        assertThat(result).isEmpty();
    }

    private static void createAssetsTable() {
        dynamoDbClient.createTable(CreateTableRequest.builder()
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
                .build());
    }

    private void clearTable() {
        assetTable.scan().items().forEach(assetTable::deleteItem);
    }

    private void seedAsset(String symbol, String name, BigDecimal price) {
        assetTable.putItem(AssetEntity.builder()
                .symbol(symbol)
                .name(name)
                .price(price)
                .build());
    }
}
