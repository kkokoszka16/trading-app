package com.example.trading.usecases.spi;

import com.example.trading.core.model.Order;
import com.example.trading.core.model.OrderId;
import com.example.trading.core.model.OrderStatus;

public interface OrderSpiPort {

    void save(Order order);

    void updateStatus(OrderId id, OrderStatus status);
}
