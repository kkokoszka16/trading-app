package com.example.trading.core.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderIdTest {

    @Test
    void given_valid_value_when_create_order_id_then_success() {
        // given
        var value = "order-123";

        // when
        var orderId = new OrderId(value);

        // then
        assertThat(orderId.value()).isEqualTo(value);
    }

    @Test
    void given_null_value_when_create_order_id_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new OrderId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("OrderId");
    }

    @Test
    void given_generate_when_called_then_returns_non_null_id() {
        // when
        var orderId = OrderId.generate();

        // then
        assertThat(orderId).isNotNull();
        assertThat(orderId.value()).isNotBlank();
    }

    @Test
    void given_generate_when_called_twice_then_returns_different_ids() {
        // when
        var first = OrderId.generate();
        var second = OrderId.generate();

        // then
        assertThat(first.value()).isNotEqualTo(second.value());
    }

    @Test
    void given_same_value_when_create_two_order_ids_then_equal() {
        // given
        var value = "same-id";

        // when
        var first = new OrderId(value);
        var second = new OrderId(value);

        // then
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void given_different_values_when_create_two_order_ids_then_not_equal() {
        // given
        var first = new OrderId("id-1");
        var second = new OrderId("id-2");

        // then
        assertThat(first).isNotEqualTo(second);
    }
}
