package com.example.trading.usecases.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderItemCommandTest {

    @Test
    void given_valid_params_when_create_then_stores_values() {
        // given
        var symbol = "AAPL";
        var quantity = 10;

        // when
        var command = new OrderItemCommand(symbol, quantity);

        // then
        assertThat(command.symbol()).isEqualTo(symbol);
        assertThat(command.quantity()).isEqualTo(quantity);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100, Integer.MAX_VALUE})
    void given_various_quantities_when_create_then_stores_quantity(int quantity) {
        // when
        var command = new OrderItemCommand("AAPL", quantity);

        // then
        assertThat(command.quantity()).isEqualTo(quantity);
    }

    @Test
    void given_same_values_when_create_two_commands_then_equal() {
        // when
        var first = new OrderItemCommand("AAPL", 10);
        var second = new OrderItemCommand("AAPL", 10);

        // then
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void given_different_symbols_when_create_two_commands_then_not_equal() {
        // when
        var first = new OrderItemCommand("AAPL", 10);
        var second = new OrderItemCommand("MSFT", 10);

        // then
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void given_different_quantities_when_create_two_commands_then_not_equal() {
        // when
        var first = new OrderItemCommand("AAPL", 10);
        var second = new OrderItemCommand("AAPL", 20);

        // then
        assertThat(first).isNotEqualTo(second);
    }
}
