package com.example.trading.adapters.web.dto;

import java.math.BigDecimal;

public record PortfolioResponse(String symbol, int totalQuantity, BigDecimal averagePrice) {}
