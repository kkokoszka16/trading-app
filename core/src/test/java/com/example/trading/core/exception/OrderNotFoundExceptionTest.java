package com.example.trading.core.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderNotFoundExceptionTest {

    @Test
    void given_order_id_when_create_then_message_contains_id() {
        // given
        var orderId = "order-abc-123";

        // when
        var exception = new OrderNotFoundException(orderId);

        // then
        assertThat(exception.getMessage()).contains(orderId);
    }

    @Test
    void given_exception_when_check_type_then_is_runtime_exception() {
        // when
        var exception = new OrderNotFoundException("id-1");

        // then
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
