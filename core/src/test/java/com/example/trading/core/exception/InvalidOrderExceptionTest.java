package com.example.trading.core.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidOrderExceptionTest {

    @Test
    void given_message_when_create_then_preserves_message() {
        // given
        var message = "Order must contain at least one item";

        // when
        var exception = new InvalidOrderException(message);

        // then
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void given_exception_when_check_type_then_is_runtime_exception() {
        // when
        var exception = new InvalidOrderException("test");

        // then
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
