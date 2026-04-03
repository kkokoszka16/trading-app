package com.example.trading.usecases.api;

import com.example.trading.core.model.PortfolioEntry;

import java.util.List;

public interface GetPortfolioApiPort {

    List<PortfolioEntry> getPortfolio(String userId);
}
