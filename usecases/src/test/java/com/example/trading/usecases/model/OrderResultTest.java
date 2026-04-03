package com.example.trading.usecases.model;

import com.example.trading.core.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderResultTest {

    @Test
    void given_valid_params_when_create_then_stores_values() {
        // given
        var orderId = "order-123";
        var status = OrderStatus.COMPLETED;
        var itemsReceived = 3;

        // when
        var result = new OrderResult(orderId, status, itemsReceived);

        // then
        assertThat(result.orderId()).isEqualTo(orderId);
        assertThat(result.status()).isEqualTo(status);
        assertThat(result.itemsReceived()).isEqualTo(itemsReceived);
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void given_each_status_when_create_result_then_preserves_status(OrderStatus status) {
        // when
        var result = new OrderResult("order-1", status, 1);

        // then
        assertThat(result.status()).isEqualTo(status);
    }

    @Test
    void given_same_values_when_create_two_results_then_equal() {
        // when
        var first = new OrderResult("order-1", OrderStatus.COMPLETED, 3);
        var second = new OrderResult("order-1", OrderStatus.COMPLETED, 3);

        // then
        assertThat(first).isEqualTo(second);
    }

    @Test
    void given_zero_items_when_create_then_stores_zero() {
        // when
        var result = new OrderResult("order-1", OrderStatus.ACCEPTED, 0);

        // then
        assertThat(result.itemsReceived()).isZero();
    }
}
