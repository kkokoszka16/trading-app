package com.example.trading.core.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DuplicateSymbolExceptionTest {

    @Test
    void given_symbol_when_create_then_message_contains_symbol() {
        // given
        var symbol = "AAPL";

        // when
        var exception = new DuplicateSymbolException(symbol);

        // then
        assertThat(exception.getMessage()).contains(symbol);
        assertThat(exception.getMessage()).contains("Duplicate");
    }

    @Test
    void given_exception_when_check_type_then_is_runtime_exception() {
        // when
        var exception = new DuplicateSymbolException("BTC");

        // then
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
