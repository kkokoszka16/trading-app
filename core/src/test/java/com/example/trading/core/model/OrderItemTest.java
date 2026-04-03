package com.example.trading.core.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderItemTest {

    @Test
    void given_valid_params_when_create_order_item_then_success() {
        // given
        var symbol = "AAPL";
        var quantity = 10;
        var price = new BigDecimal("178.50");

        // when
        var item = new OrderItem(symbol, quantity, price);

        // then
        assertThat(item.symbol()).isEqualTo(symbol);
        assertThat(item.quantity()).isEqualTo(quantity);
        assertThat(item.priceSnapshot()).isEqualByComparingTo(price);
    }

    @Test
    void given_null_symbol_when_create_order_item_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new OrderItem(null, 1, BigDecimal.TEN))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void given_null_price_when_create_order_item_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new OrderItem("AAPL", 1, null))
                .isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void given_non_positive_quantity_when_create_order_item_then_throws_exception(int quantity) {
        // when / then
        assertThatThrownBy(() -> new OrderItem("AAPL", quantity, BigDecimal.TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }
}
