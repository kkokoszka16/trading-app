package com.example.trading.adapters.web.controller;

import com.example.trading.adapters.web.dto.OrderResponse;
import com.example.trading.adapters.web.dto.PlaceOrderRequest;
import com.example.trading.adapters.web.mapper.OrderWebMapper;
import com.example.trading.usecases.api.PlaceOrderApiPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final PlaceOrderApiPort placeOrderApiPort;
    private final OrderWebMapper orderWebMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        var command = orderWebMapper.toCommand(request);
        var result = placeOrderApiPort.placeOrder(command);
        return orderWebMapper.toResponse(result);
    }
}
