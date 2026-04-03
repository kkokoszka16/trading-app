package com.example.trading.usecases.service;

import com.example.trading.core.exception.AssetNotFoundException;
import com.example.trading.core.model.Order;
import com.example.trading.core.model.OrderId;
import com.example.trading.core.model.OrderItem;
import com.example.trading.core.model.OrderStatus;
import com.example.trading.core.service.OrderValidator;
import com.example.trading.core.service.OrderValidator.OrderValidationItem;
import com.example.trading.usecases.api.PlaceOrderApiPort;
import com.example.trading.usecases.model.OrderItemCommand;
import com.example.trading.usecases.model.OrderResult;
import com.example.trading.usecases.model.PlaceOrderCommand;
import com.example.trading.usecases.spi.AssetSpiPort;
import com.example.trading.usecases.spi.OrderSpiPort;

import java.time.Instant;
import java.util.List;

public class PlaceOrderService implements PlaceOrderApiPort {

    private final OrderValidator orderValidator;
    private final AssetSpiPort assetSpiPort;
    private final OrderSpiPort orderSpiPort;

    public PlaceOrderService(OrderValidator orderValidator,
                             AssetSpiPort assetSpiPort,
                             OrderSpiPort orderSpiPort) {
        this.orderValidator = orderValidator;
        this.assetSpiPort = assetSpiPort;
        this.orderSpiPort = orderSpiPort;
    }

    @Override
    public OrderResult placeOrder(PlaceOrderCommand command) {
        var validationItems = toValidationItems(command.items());
        orderValidator.validate(validationItems);

        var orderItems = resolveOrderItems(command.items());
        var orderId = OrderId.generate();

        var order = new Order(orderId, command.userId(), orderItems, OrderStatus.ACCEPTED, Instant.now());
        orderSpiPort.save(order);

        orderSpiPort.updateStatus(orderId, OrderStatus.COMPLETED);

        return new OrderResult(orderId.value(), OrderStatus.COMPLETED, orderItems.size());
    }

    private List<OrderValidationItem> toValidationItems(List<OrderItemCommand> items) {
        return items.stream()
                .map(item -> new OrderValidationItem(item.symbol(), item.quantity()))
                .toList();
    }

    private List<OrderItem> resolveOrderItems(List<OrderItemCommand> items) {
        return items.stream()
                .map(this::resolveOrderItem)
                .toList();
    }

    private OrderItem resolveOrderItem(OrderItemCommand itemCommand) {
        var asset = assetSpiPort.findBySymbol(itemCommand.symbol())
                .orElseThrow(() -> new AssetNotFoundException(itemCommand.symbol()));

        return new OrderItem(itemCommand.symbol(), itemCommand.quantity(), asset.price());
    }
}
