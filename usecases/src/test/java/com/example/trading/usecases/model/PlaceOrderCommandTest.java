package com.example.trading.usecases.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlaceOrderCommandTest {

    private static final OrderItemCommand APPLE_COMMAND = new OrderItemCommand("AAPL", 10);

    @Test
    void given_valid_params_when_create_command_then_success() {
        // given
        var userId = "user-1";
        var items = List.of(APPLE_COMMAND);

        // when
        var command = new PlaceOrderCommand(userId, items);

        // then
        assertThat(command.userId()).isEqualTo(userId);
        assertThat(command.items()).containsExactly(APPLE_COMMAND);
    }

    @Test
    void given_null_user_id_when_create_command_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new PlaceOrderCommand(null, List.of(APPLE_COMMAND)))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("User ID");
    }

    @Test
    void given_null_items_when_create_command_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new PlaceOrderCommand("user-1", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Items");
    }

    @Test
    void given_mutable_list_when_create_command_then_items_are_immutable() {
        // given
        var mutableItems = new ArrayList<>(List.of(APPLE_COMMAND));

        // when
        var command = new PlaceOrderCommand("user-1", mutableItems);

        // then
        assertThatThrownBy(() -> command.items().add(new OrderItemCommand("MSFT", 5)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void given_mutable_list_when_create_command_then_original_mutation_does_not_affect_command() {
        // given
        var mutableItems = new ArrayList<>(List.of(APPLE_COMMAND));
        var command = new PlaceOrderCommand("user-1", mutableItems);

        // when
        mutableItems.add(new OrderItemCommand("MSFT", 5));

        // then
        assertThat(command.items()).hasSize(1);
    }

    @Test
    void given_empty_items_when_create_command_then_success() {
        // when
        var command = new PlaceOrderCommand("user-1", List.of());

        // then
        assertThat(command.items()).isEmpty();
    }

    @Test
    void given_multiple_items_when_create_command_then_preserves_order() {
        // given
        var msftCommand = new OrderItemCommand("MSFT", 5);
        var items = List.of(APPLE_COMMAND, msftCommand);

        // when
        var command = new PlaceOrderCommand("user-1", items);

        // then
        assertThat(command.items()).containsExactly(APPLE_COMMAND, msftCommand);
    }
}
