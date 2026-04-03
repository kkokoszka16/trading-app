package com.example.trading.usecases.api;

import com.example.trading.usecases.model.OrderResult;
import com.example.trading.usecases.model.PlaceOrderCommand;

public interface PlaceOrderApiPort {

    OrderResult placeOrder(PlaceOrderCommand command);
}
