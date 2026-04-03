package com.example.trading.adapters.web.dto;

import java.math.BigDecimal;

public record AssetResponse(String symbol, String name, BigDecimal price) {}
