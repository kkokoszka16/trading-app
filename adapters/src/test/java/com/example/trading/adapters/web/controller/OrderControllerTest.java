package com.example.trading.adapters.web.controller;

import com.example.trading.adapters.web.handler.GlobalExceptionHandler;
import com.example.trading.adapters.web.mapper.OrderWebMapper;
import com.example.trading.core.model.OrderStatus;
import com.example.trading.usecases.api.PlaceOrderApiPort;
import com.example.trading.usecases.model.OrderItemCommand;
import com.example.trading.usecases.model.OrderResult;
import com.example.trading.usecases.model.PlaceOrderCommand;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import({GlobalExceptionHandler.class, OrderControllerTest.MapperConfig.class})
class OrderControllerTest {

    @TestConfiguration
    static class MapperConfig {
        @Bean
        public OrderWebMapper orderWebMapper() {
            return new OrderWebMapper() {
                @Override
                public PlaceOrderCommand toCommand(com.example.trading.adapters.web.dto.PlaceOrderRequest request) {
                    var items = request.assets().stream()
                            .map(r -> new OrderItemCommand(r.symbol(), r.quantity()))
                            .toList();
                    return new PlaceOrderCommand(request.userId(), items);
                }

                @Override
                public OrderItemCommand toItemCommand(com.example.trading.adapters.web.dto.OrderItemRequest request) {
                    return new OrderItemCommand(request.symbol(), request.quantity());
                }

                @Override
                public List<OrderItemCommand> toItemCommands(List<com.example.trading.adapters.web.dto.OrderItemRequest> requests) {
                    return requests.stream().map(this::toItemCommand).toList();
                }

                @Override
                public com.example.trading.adapters.web.dto.OrderResponse toResponse(OrderResult result) {
                    return new com.example.trading.adapters.web.dto.OrderResponse(
                            result.orderId(), result.status().name(), result.itemsReceived()
                    );
                }
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PlaceOrderApiPort placeOrderApiPort;

    @Test
    void given_valid_request_when_place_order_then_returns_201() throws Exception {
        // given
        var result = new OrderResult("order-123", OrderStatus.COMPLETED, 1);
        given(placeOrderApiPort.placeOrder(any())).willReturn(result);

        var request = Map.of(
                "userId", "user-1",
                "assets", List.of(Map.of("symbol", "AAPL", "quantity", 10))
        );

        // when / then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value("order-123"))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.itemsReceived").value(1));
    }

    @Test
    void given_blank_user_id_when_place_order_then_returns_400() throws Exception {
        // given
        var request = Map.of(
                "userId", "",
                "assets", List.of(Map.of("symbol", "AAPL", "quantity", 10))
        );

        // when / then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_empty_assets_when_place_order_then_returns_400() throws Exception {
        // given
        var request = Map.of(
                "userId", "user-1",
                "assets", List.of()
        );

        // when / then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_missing_body_when_place_order_then_returns_400() throws Exception {
        // when / then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
