package com.example.trading.usecases.service;

import com.example.trading.core.exception.AssetNotFoundException;
import com.example.trading.core.exception.DuplicateSymbolException;
import com.example.trading.core.exception.InvalidOrderException;
import com.example.trading.core.model.Asset;
import com.example.trading.core.model.Order;
import com.example.trading.core.model.OrderId;
import com.example.trading.core.model.OrderStatus;
import com.example.trading.core.service.OrderValidator;
import com.example.trading.usecases.model.OrderItemCommand;
import com.example.trading.usecases.model.PlaceOrderCommand;
import com.example.trading.usecases.spi.AssetSpiPort;
import com.example.trading.usecases.spi.OrderSpiPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class PlaceOrderServiceIT {

    private static final String USER_ID = "user-1";
    private static final String APPLE_SYMBOL = "AAPL";
    private static final String MICROSOFT_SYMBOL = "MSFT";
    private static final BigDecimal APPLE_PRICE = new BigDecimal("178.50");
    private static final BigDecimal MICROSOFT_PRICE = new BigDecimal("378.90");
    private static final int TEN_SHARES = 10;
    private static final int FIVE_SHARES = 5;

    @Mock
    private AssetSpiPort assetSpiPort;

    @Mock
    private OrderSpiPort orderSpiPort;

    private PlaceOrderService placeOrderService;

    @BeforeEach
    void setUp() {
        var orderValidator = new OrderValidator();
        placeOrderService = new PlaceOrderService(orderValidator, assetSpiPort, orderSpiPort);
    }

    @Test
    void given_valid_single_item_order_when_place_order_then_returns_completed_result() {
        // given
        given(assetSpiPort.findBySymbol(APPLE_SYMBOL))
                .willReturn(Optional.of(new Asset(APPLE_SYMBOL, "Apple Inc.", APPLE_PRICE)));

        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand(APPLE_SYMBOL, TEN_SHARES)
        ));

        // when
        var result = placeOrderService.placeOrder(command);

        // then
        assertThat(result.orderId()).isNotBlank();
        assertThat(result.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(result.itemsReceived()).isEqualTo(1);
    }

    @Test
    void given_valid_multi_item_order_when_place_order_then_saves_order_with_resolved_prices() {
        // given
        given(assetSpiPort.findBySymbol(APPLE_SYMBOL))
                .willReturn(Optional.of(new Asset(APPLE_SYMBOL, "Apple Inc.", APPLE_PRICE)));
        given(assetSpiPort.findBySymbol(MICROSOFT_SYMBOL))
                .willReturn(Optional.of(new Asset(MICROSOFT_SYMBOL, "Microsoft Corporation", MICROSOFT_PRICE)));

        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand(APPLE_SYMBOL, TEN_SHARES),
                new OrderItemCommand(MICROSOFT_SYMBOL, FIVE_SHARES)
        ));

        // when
        var result = placeOrderService.placeOrder(command);

        // then
        assertThat(result.itemsReceived()).isEqualTo(2);

        var orderCaptor = ArgumentCaptor.forClass(Order.class);
        then(orderSpiPort).should().save(orderCaptor.capture());

        var savedOrder = orderCaptor.getValue();
        assertThat(savedOrder.userId()).isEqualTo(USER_ID);
        assertThat(savedOrder.items()).hasSize(2);
        assertThat(savedOrder.items().getFirst().priceSnapshot()).isEqualByComparingTo(APPLE_PRICE);
        assertThat(savedOrder.items().get(1).priceSnapshot()).isEqualByComparingTo(MICROSOFT_PRICE);
        assertThat(savedOrder.status()).isEqualTo(OrderStatus.ACCEPTED);
    }

    @Test
    void given_valid_order_when_place_order_then_updates_status_to_completed() {
        // given
        given(assetSpiPort.findBySymbol(APPLE_SYMBOL))
                .willReturn(Optional.of(new Asset(APPLE_SYMBOL, "Apple Inc.", APPLE_PRICE)));

        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand(APPLE_SYMBOL, TEN_SHARES)
        ));

        // when
        placeOrderService.placeOrder(command);

        // then
        then(orderSpiPort).should().save(any(Order.class));
        then(orderSpiPort).should().updateStatus(any(OrderId.class), eq(OrderStatus.COMPLETED));
    }

    @Test
    void given_unknown_asset_when_place_order_then_throws_asset_not_found() {
        // given
        given(assetSpiPort.findBySymbol("UNKNOWN"))
                .willReturn(Optional.empty());

        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand("UNKNOWN", TEN_SHARES)
        ));

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(AssetNotFoundException.class)
                .hasMessageContaining("UNKNOWN");

        then(orderSpiPort).should(never()).save(any());
    }

    @Test
    void given_empty_items_when_place_order_then_throws_invalid_order() {
        // given
        var command = new PlaceOrderCommand(USER_ID, Collections.emptyList());

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("at least one item");

        then(orderSpiPort).should(never()).save(any());
        then(assetSpiPort).should(never()).findBySymbol(any());
    }

    @Test
    void given_duplicate_symbols_when_place_order_then_throws_duplicate_symbol() {
        // given
        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand(APPLE_SYMBOL, TEN_SHARES),
                new OrderItemCommand(APPLE_SYMBOL, FIVE_SHARES)
        ));

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(DuplicateSymbolException.class)
                .hasMessageContaining(APPLE_SYMBOL);

        then(orderSpiPort).should(never()).save(any());
    }

    @Test
    void given_negative_quantity_when_place_order_then_throws_invalid_order() {
        // given
        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand(APPLE_SYMBOL, -5)
        ));

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void given_zero_quantity_when_place_order_then_throws_invalid_order() {
        // given
        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand(APPLE_SYMBOL, 0)
        ));

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void given_first_asset_exists_second_missing_when_place_order_then_throws_asset_not_found_for_second() {
        // given
        given(assetSpiPort.findBySymbol(APPLE_SYMBOL))
                .willReturn(Optional.of(new Asset(APPLE_SYMBOL, "Apple Inc.", APPLE_PRICE)));
        given(assetSpiPort.findBySymbol("UNKNOWN"))
                .willReturn(Optional.empty());

        var command = new PlaceOrderCommand(USER_ID, List.of(
                new OrderItemCommand(APPLE_SYMBOL, TEN_SHARES),
                new OrderItemCommand("UNKNOWN", FIVE_SHARES)
        ));

        // when / then
        assertThatThrownBy(() -> placeOrderService.placeOrder(command))
                .isInstanceOf(AssetNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }
}
