package com.example.trading.adapters.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

@Component
public class RedisHealthIndicator implements HealthIndicator {

    private static final String REDIS_COMPONENT = "redis";

    private final RedisConnectionFactory redisConnectionFactory;

    public RedisHealthIndicator(RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }

    @Override
    public Health health() {
        try (var connection = redisConnectionFactory.getConnection()) {
            var pong = connection.ping();
            if ("PONG".equals(pong)) {
                return Health.up()
                        .withDetail(REDIS_COMPONENT, "available")
                        .build();
            }
            return Health.down()
                    .withDetail(REDIS_COMPONENT, "unexpected response: " + pong)
                    .build();
        } catch (Exception exception) {
            return Health.down()
                    .withDetail(REDIS_COMPONENT, "unavailable")
                    .withException(exception)
                    .build();
        }
    }
}
