package com.example.trading.adapters.web.mapper;

import com.example.trading.adapters.web.dto.OrderItemRequest;
import com.example.trading.adapters.web.dto.OrderResponse;
import com.example.trading.adapters.web.dto.PlaceOrderRequest;
import com.example.trading.usecases.model.OrderItemCommand;
import com.example.trading.usecases.model.OrderResult;
import com.example.trading.usecases.model.PlaceOrderCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderWebMapper {

    @Mapping(source = "assets", target = "items")
    PlaceOrderCommand toCommand(PlaceOrderRequest request);

    OrderItemCommand toItemCommand(OrderItemRequest request);

    List<OrderItemCommand> toItemCommands(List<OrderItemRequest> requests);

    @Mapping(target = "status", expression = "java(result.status().name())")
    OrderResponse toResponse(OrderResult result);
}
