package com.example.trading.core.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private static final OrderId VALID_ID = OrderId.generate();
    private static final String VALID_USER_ID = "user-1";
    private static final Instant VALID_CREATED_AT = Instant.parse("2026-01-15T10:00:00Z");
    private static final OrderItem APPLE_ITEM = new OrderItem("AAPL", 10, new BigDecimal("178.50"));

    @Test
    void given_valid_params_when_create_order_then_success() {
        // given
        var items = List.of(APPLE_ITEM);

        // when
        var order = new Order(VALID_ID, VALID_USER_ID, items, OrderStatus.ACCEPTED, VALID_CREATED_AT);

        // then
        assertThat(order.id()).isEqualTo(VALID_ID);
        assertThat(order.userId()).isEqualTo(VALID_USER_ID);
        assertThat(order.items()).containsExactly(APPLE_ITEM);
        assertThat(order.status()).isEqualTo(OrderStatus.ACCEPTED);
        assertThat(order.createdAt()).isEqualTo(VALID_CREATED_AT);
    }

    @Test
    void given_null_id_when_create_order_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Order(null, VALID_USER_ID, List.of(APPLE_ITEM), OrderStatus.ACCEPTED, VALID_CREATED_AT))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Order ID");
    }

    @Test
    void given_null_user_id_when_create_order_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Order(VALID_ID, null, List.of(APPLE_ITEM), OrderStatus.ACCEPTED, VALID_CREATED_AT))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("User ID");
    }

    @Test
    void given_null_items_when_create_order_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Order(VALID_ID, VALID_USER_ID, null, OrderStatus.ACCEPTED, VALID_CREATED_AT))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Items");
    }

    @Test
    void given_null_status_when_create_order_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Order(VALID_ID, VALID_USER_ID, List.of(APPLE_ITEM), null, VALID_CREATED_AT))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Status");
    }

    @Test
    void given_null_created_at_when_create_order_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Order(VALID_ID, VALID_USER_ID, List.of(APPLE_ITEM), OrderStatus.ACCEPTED, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Created at");
    }

    @Test
    void given_mutable_list_when_create_order_then_items_are_immutable() {
        // given
        var mutableItems = new ArrayList<>(List.of(APPLE_ITEM));

        // when
        var order = new Order(VALID_ID, VALID_USER_ID, mutableItems, OrderStatus.ACCEPTED, VALID_CREATED_AT);

        // then
        assertThatThrownBy(() -> order.items().add(new OrderItem("MSFT", 5, new BigDecimal("300.00"))))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void given_mutable_list_when_create_order_then_original_list_mutation_does_not_affect_order() {
        // given
        var mutableItems = new ArrayList<>(List.of(APPLE_ITEM));
        var order = new Order(VALID_ID, VALID_USER_ID, mutableItems, OrderStatus.ACCEPTED, VALID_CREATED_AT);

        // when
        mutableItems.add(new OrderItem("MSFT", 5, new BigDecimal("300.00")));

        // then
        assertThat(order.items()).hasSize(1);
    }

    @Test
    void given_empty_items_when_create_order_then_success() {
        // when
        var order = new Order(VALID_ID, VALID_USER_ID, List.of(), OrderStatus.ACCEPTED, VALID_CREATED_AT);

        // then
        assertThat(order.items()).isEmpty();
    }

    @Test
    void given_multiple_items_when_create_order_then_preserves_all() {
        // given
        var msftItem = new OrderItem("MSFT", 5, new BigDecimal("378.90"));
        var items = List.of(APPLE_ITEM, msftItem);

        // when
        var order = new Order(VALID_ID, VALID_USER_ID, items, OrderStatus.ACCEPTED, VALID_CREATED_AT);

        // then
        assertThat(order.items()).hasSize(2).containsExactly(APPLE_ITEM, msftItem);
    }
}
