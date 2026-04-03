package com.example.trading.adapters.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record OrderItemRequest(
        @NotBlank String symbol,
        @Min(1) int quantity) {}
