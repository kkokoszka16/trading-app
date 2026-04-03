package com.example.trading.core.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void given_order_status_enum_when_values_then_contains_all_statuses() {
        // when
        var values = OrderStatus.values();

        // then
        assertThat(values).containsExactlyInAnyOrder(
                OrderStatus.ACCEPTED,
                OrderStatus.COMPLETED,
                OrderStatus.REJECTED
        );
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void given_each_status_when_value_of_then_round_trips(OrderStatus status) {
        // when
        var result = OrderStatus.valueOf(status.name());

        // then
        assertThat(result).isEqualTo(status);
    }
}
