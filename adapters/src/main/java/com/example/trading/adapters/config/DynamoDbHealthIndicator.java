package com.example.trading.adapters.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Component
public class DynamoDbHealthIndicator implements HealthIndicator {

    private static final String DYNAMODB_COMPONENT = "dynamodb";

    private final DynamoDbClient dynamoDbClient;

    public DynamoDbHealthIndicator(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }

    @Override
    public Health health() {
        try {
            var tables = dynamoDbClient.listTables();
            return Health.up()
                    .withDetail(DYNAMODB_COMPONENT, "available")
                    .withDetail("tables", tables.tableNames().size())
                    .build();
        } catch (Exception exception) {
            return Health.down()
                    .withDetail(DYNAMODB_COMPONENT, "unavailable")
                    .withException(exception)
                    .build();
        }
    }
}
