package com.example.trading.adapters.config;

import com.example.trading.adapters.persistence.dynamodb.entity.AssetEntity;
import com.example.trading.adapters.persistence.dynamodb.entity.OrderItemEntity;
import com.example.trading.adapters.persistence.dynamodb.mapper.AssetEntityMapper;
import com.example.trading.adapters.persistence.dynamodb.mapper.OrderEntityMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.net.URI;

@Configuration
public class DynamoDbConfig {

    private static final String ASSETS_TABLE = "assets";
    private static final String ORDERS_TABLE = "orders";
    private static final String GSI1_INDEX = "gsi1";

    @Value("${aws.dynamodb.endpoint}")
    private String dynamoDbEndpoint;

    @Value("${aws.dynamodb.region}")
    private String awsRegion;

    @Bean
    public DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
                .endpointOverride(URI.create(dynamoDbEndpoint))
                .region(Region.of(awsRegion))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("local", "local")
                ))
                .build();
    }

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient dynamoDbClient) {
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }

    @Bean
    public DynamoDbTable<AssetEntity> assetTable(DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(ASSETS_TABLE, TableSchema.fromBean(AssetEntity.class));
    }

    @Bean
    public DynamoDbTable<OrderItemEntity> orderTable(DynamoDbEnhancedClient enhancedClient) {
        return enhancedClient.table(ORDERS_TABLE, TableSchema.fromBean(OrderItemEntity.class));
    }

    @Bean
    public DynamoDbIndex<OrderItemEntity> orderGsi1Index(DynamoDbTable<OrderItemEntity> orderTable) {
        return orderTable.index(GSI1_INDEX);
    }

    @Bean
    public AssetEntityMapper assetEntityMapper() {
        return new AssetEntityMapper();
    }

    @Bean
    public OrderEntityMapper orderEntityMapper() {
        return new OrderEntityMapper();
    }
}
