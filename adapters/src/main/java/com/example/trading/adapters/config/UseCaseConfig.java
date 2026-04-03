package com.example.trading.adapters.config;

import com.example.trading.core.service.OrderValidator;
import com.example.trading.core.service.PortfolioCalculator;
import com.example.trading.usecases.service.GetPortfolioService;
import com.example.trading.usecases.service.ListAssetsService;
import com.example.trading.usecases.service.PlaceOrderService;
import com.example.trading.usecases.spi.AssetSpiPort;
import com.example.trading.usecases.spi.OrderSpiPort;
import com.example.trading.usecases.spi.PortfolioSpiPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public OrderValidator orderValidator() {
        return new OrderValidator();
    }

    @Bean
    public PortfolioCalculator portfolioCalculator() {
        return new PortfolioCalculator();
    }

    @Bean
    public ListAssetsService listAssetsService(AssetSpiPort assetSpiPort) {
        return new ListAssetsService(assetSpiPort);
    }

    @Bean
    public PlaceOrderService placeOrderService(OrderValidator orderValidator,
                                               AssetSpiPort assetSpiPort,
                                               OrderSpiPort orderSpiPort) {
        return new PlaceOrderService(orderValidator, assetSpiPort, orderSpiPort);
    }

    @Bean
    public GetPortfolioService getPortfolioService(PortfolioSpiPort portfolioSpiPort,
                                                   PortfolioCalculator portfolioCalculator) {
        return new GetPortfolioService(portfolioSpiPort, portfolioCalculator);
    }
}
