package com.example.trading.usecases.spi;

import com.example.trading.core.model.OrderItem;

import java.util.List;

public interface PortfolioSpiPort {

    List<OrderItem> findCompletedItemsByUserId(String userId);
}
