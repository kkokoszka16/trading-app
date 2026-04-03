package com.example.trading.core.service;

import com.example.trading.core.exception.DuplicateSymbolException;
import com.example.trading.core.exception.InvalidOrderException;
import com.example.trading.core.service.OrderValidator.OrderValidationItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderValidatorTest {

    private final OrderValidator orderValidator = new OrderValidator();

    @Test
    void given_valid_items_when_validate_then_no_exception() {
        // given
        var items = List.of(
                new OrderValidationItem("AAPL", 10),
                new OrderValidationItem("MSFT", 5)
        );

        // when / then
        assertThatCode(() -> orderValidator.validate(items))
                .doesNotThrowAnyException();
    }

    @Test
    void given_null_items_when_validate_then_throws_invalid_order() {
        // when / then
        assertThatThrownBy(() -> orderValidator.validate(null))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void given_empty_items_when_validate_then_throws_invalid_order() {
        // given
        var items = Collections.<OrderValidationItem>emptyList();

        // when / then
        assertThatThrownBy(() -> orderValidator.validate(items))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("at least one item");
    }

    @Test
    void given_301_items_when_validate_then_throws_invalid_order() {
        // given
        var items = IntStream.rangeClosed(1, 301)
                .mapToObj(i -> new OrderValidationItem("SYM" + i, 1))
                .toList();

        // when / then
        assertThatThrownBy(() -> orderValidator.validate(items))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("300");
    }

    @Test
    void given_exactly_300_items_when_validate_then_no_exception() {
        // given
        var items = IntStream.rangeClosed(1, 300)
                .mapToObj(i -> new OrderValidationItem("SYM" + i, 1))
                .toList();

        // when / then
        assertThatCode(() -> orderValidator.validate(items))
                .doesNotThrowAnyException();
    }

    @Test
    void given_duplicate_symbols_when_validate_then_throws_duplicate_symbol() {
        // given
        var items = List.of(
                new OrderValidationItem("AAPL", 10),
                new OrderValidationItem("AAPL", 5)
        );

        // when / then
        assertThatThrownBy(() -> orderValidator.validate(items))
                .isInstanceOf(DuplicateSymbolException.class)
                .hasMessageContaining("AAPL");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void given_non_positive_quantity_when_validate_then_throws_invalid_order(int quantity) {
        // given
        var items = List.of(new OrderValidationItem("AAPL", quantity));

        // when / then
        assertThatThrownBy(() -> orderValidator.validate(items))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void given_single_valid_item_when_validate_then_no_exception() {
        // given
        var items = List.of(new OrderValidationItem("AAPL", 1));

        // when / then
        assertThatCode(() -> orderValidator.validate(items))
                .doesNotThrowAnyException();
    }

    @Test
    void given_non_positive_quantity_when_validate_then_message_contains_symbol() {
        // given
        var items = List.of(new OrderValidationItem("BTC", -5));

        // when / then
        assertThatThrownBy(() -> orderValidator.validate(items))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("BTC");
    }

    @Test
    void given_duplicate_among_many_when_validate_then_throws_for_duplicate() {
        // given
        var items = List.of(
                new OrderValidationItem("AAPL", 10),
                new OrderValidationItem("MSFT", 5),
                new OrderValidationItem("GOOG", 3),
                new OrderValidationItem("MSFT", 7)
        );

        // when / then
        assertThatThrownBy(() -> orderValidator.validate(items))
                .isInstanceOf(DuplicateSymbolException.class)
                .hasMessageContaining("MSFT");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 150, 299, 300})
    void given_item_count_within_limit_when_validate_then_no_exception(int count) {
        // given
        var items = IntStream.rangeClosed(1, count)
                .mapToObj(i -> new OrderValidationItem("SYM" + i, 1))
                .toList();

        // when / then
        assertThatCode(() -> orderValidator.validate(items))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {Integer.MIN_VALUE, -1000})
    void given_extremely_negative_quantity_when_validate_then_throws(int quantity) {
        // given
        var items = List.of(new OrderValidationItem("AAPL", quantity));

        // when / then
        assertThatThrownBy(() -> orderValidator.validate(items))
                .isInstanceOf(InvalidOrderException.class);
    }
}
