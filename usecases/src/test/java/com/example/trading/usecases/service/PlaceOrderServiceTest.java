package com.example.trading.usecases.service;

import com.example.trading.core.exception.AssetNotFoundException;
import com.example.trading.core.exception.DuplicateSymbolException;
import com.example.trading.core.exception.InvalidOrderException;
import com.example.trading.core.model.Asset;
import com.example.trading.core.model.OrderStatus;
import com.example.trading.core.service.OrderValidator;
import com.example.trading.usecases.model.OrderItemCommand;
import com.example.trading.usecases.model.PlaceOrderCommand;
import com.example.trading.usecases.spi.AssetSpiPort;
import com.example.trading.usecases.spi.OrderSpiPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class PlaceOrderServiceTest {

    @Spy
    private OrderValidator orderValidator = new OrderValidator();

    @Mock
    private AssetSpiPort assetSpiPort;

    @Mock
    private OrderSpiPort orderSpiPort;

    @InjectMocks
    private PlaceOrderService placeOrderService;

    private static final Asset APPLE = new Asset("AAPL", "Apple Inc.", new BigDecimal("178.50"));
    private static final Asset MICROSOFT = new Asset("MSFT", "Microsoft Corporation", new BigDecimal("378.90"));

    @Test
    void given_valid_command_when_place_order_then_returns_completed() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));

        // when
        var result = placeOrderService.placeOrder(command);

        // then
        assertThat(result.orderId()).isNotBlank();
        assertThat(result.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(result.itemsReceived()).isEqualTo(1);
    }

    @Test
    void given_unknown_symbol_when_place_order_then_throws_asset_not_found() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("UNKNOWN", 10)
        ));
        given(assetSpiPort.findBySymbol("UNKNOWN")).willReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(AssetNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    void given_duplicate_symbols_when_place_order_then_throws_duplicate() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10),
                new OrderItemCommand("AAPL", 5)
        ));

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(DuplicateSymbolException.class);
    }

    @Test
    void given_valid_order_when_place_order_then_saves_order() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));

        // when
        placeOrderService.placeOrder(command);

        // then
        then(orderSpiPort).should().save(any());
    }

    @Test
    void given_valid_order_when_place_order_then_transitions_to_completed() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));

        // when
        placeOrderService.placeOrder(command);

        // then
        then(orderSpiPort).should().updateStatus(any(), eq(OrderStatus.COMPLETED));
    }

    @Test
    void given_multiple_items_when_place_order_then_returns_correct_count() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10),
                new OrderItemCommand("MSFT", 5)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));
        given(assetSpiPort.findBySymbol("MSFT")).willReturn(Optional.of(MICROSOFT));

        // when
        var result = placeOrderService.placeOrder(command);

        // then
        assertThat(result.itemsReceived()).isEqualTo(2);
    }

    @Test
    void given_valid_order_when_place_order_then_validator_is_invoked() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));

        // when
        placeOrderService.placeOrder(command);

        // then
        then(orderValidator).should().validate(any());
    }

    @Test
    void given_valid_order_when_place_order_then_order_id_is_unique_per_call() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));

        // when
        var firstResult = placeOrderService.placeOrder(command);
        var secondResult = placeOrderService.placeOrder(command);

        // then
        assertThat(firstResult.orderId()).isNotEqualTo(secondResult.orderId());
    }

    @Test
    void given_empty_items_when_place_order_then_throws_invalid_order() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of());

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void given_second_asset_unknown_when_place_order_then_throws_for_unknown() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10),
                new OrderItemCommand("UNKNOWN", 5)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));
        given(assetSpiPort.findBySymbol("UNKNOWN")).willReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(AssetNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    void given_valid_order_when_place_order_then_save_is_called_before_status_update() {
        // given
        var command = new PlaceOrderCommand("user-1", List.of(
                new OrderItemCommand("AAPL", 10)
        ));
        given(assetSpiPort.findBySymbol("AAPL")).willReturn(Optional.of(APPLE));

        // when
        placeOrderService.placeOrder(command);

        // then
        var inOrder = org.mockito.Mockito.inOrder(orderSpiPort);
        inOrder.verify(orderSpiPort).save(any());
        inOrder.verify(orderSpiPort).updateStatus(any(), eq(OrderStatus.COMPLETED));
    }
}
