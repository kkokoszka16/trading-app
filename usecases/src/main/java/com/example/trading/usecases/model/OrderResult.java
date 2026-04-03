package com.example.trading.usecases.model;

import com.example.trading.core.model.OrderStatus;

public record OrderResult(String orderId, OrderStatus status, int itemsReceived) {}
