package com.example.trading.usecases.service;

import com.example.trading.core.model.PortfolioEntry;
import com.example.trading.core.service.PortfolioCalculator;
import com.example.trading.usecases.api.GetPortfolioApiPort;
import com.example.trading.usecases.spi.PortfolioSpiPort;

import java.util.List;

public class GetPortfolioService implements GetPortfolioApiPort {

    private final PortfolioSpiPort portfolioSpiPort;
    private final PortfolioCalculator portfolioCalculator;

    public GetPortfolioService(PortfolioSpiPort portfolioSpiPort,
                               PortfolioCalculator portfolioCalculator) {
        this.portfolioSpiPort = portfolioSpiPort;
        this.portfolioCalculator = portfolioCalculator;
    }

    @Override
    public List<PortfolioEntry> getPortfolio(String userId) {
        var completedItems = portfolioSpiPort.findCompletedItemsByUserId(userId);
        return portfolioCalculator.calculate(completedItems);
    }
}
