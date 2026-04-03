package com.example.trading.usecases.service;

import com.example.trading.core.model.OrderItem;
import com.example.trading.core.model.PortfolioEntry;
import com.example.trading.core.service.PortfolioCalculator;
import com.example.trading.usecases.spi.PortfolioSpiPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class GetPortfolioServiceIT {

    private static final String USER_ID = "user-1";
    private static final String APPLE_SYMBOL = "AAPL";
    private static final String MICROSOFT_SYMBOL = "MSFT";
    private static final BigDecimal APPLE_PRICE_FIRST = new BigDecimal("150.00");
    private static final BigDecimal APPLE_PRICE_SECOND = new BigDecimal("160.00");
    private static final BigDecimal MICROSOFT_PRICE = new BigDecimal("378.90");
    private static final int TEN_SHARES = 10;
    private static final int TWENTY_SHARES = 20;
    private static final int FIVE_SHARES = 5;

    @Mock
    private PortfolioSpiPort portfolioSpiPort;

    private GetPortfolioService getPortfolioService;

    @BeforeEach
    void setUp() {
        var portfolioCalculator = new PortfolioCalculator();
        getPortfolioService = new GetPortfolioService(portfolioSpiPort, portfolioCalculator);
    }

    @Test
    void given_completed_orders_with_same_symbol_when_get_portfolio_then_aggregates_quantities() {
        // given
        var items = List.of(
                new OrderItem(APPLE_SYMBOL, TEN_SHARES, APPLE_PRICE_FIRST),
                new OrderItem(APPLE_SYMBOL, TWENTY_SHARES, APPLE_PRICE_SECOND)
        );
        given(portfolioSpiPort.findCompletedItemsByUserId(USER_ID)).willReturn(items);

        // when
        var portfolio = getPortfolioService.getPortfolio(USER_ID);

        // then
        assertThat(portfolio).hasSize(1);

        var entry = portfolio.getFirst();
        assertThat(entry.symbol()).isEqualTo(APPLE_SYMBOL);
        assertThat(entry.totalQuantity()).isEqualTo(30);
    }

    @Test
    void given_completed_orders_with_same_symbol_when_get_portfolio_then_calculates_weighted_average_price() {
        // given
        var items = List.of(
                new OrderItem(APPLE_SYMBOL, TEN_SHARES, APPLE_PRICE_FIRST),
                new OrderItem(APPLE_SYMBOL, TWENTY_SHARES, APPLE_PRICE_SECOND)
        );
        given(portfolioSpiPort.findCompletedItemsByUserId(USER_ID)).willReturn(items);

        // when
        var portfolio = getPortfolioService.getPortfolio(USER_ID);

        // then
        var expectedAverage = new BigDecimal("156.67");
        assertThat(portfolio.getFirst().averagePrice()).isEqualByComparingTo(expectedAverage);
    }

    @Test
    void given_multiple_symbols_when_get_portfolio_then_returns_separate_entries() {
        // given
        var items = List.of(
                new OrderItem(APPLE_SYMBOL, TEN_SHARES, APPLE_PRICE_FIRST),
                new OrderItem(MICROSOFT_SYMBOL, FIVE_SHARES, MICROSOFT_PRICE)
        );
        given(portfolioSpiPort.findCompletedItemsByUserId(USER_ID)).willReturn(items);

        // when
        var portfolio = getPortfolioService.getPortfolio(USER_ID);

        // then
        assertThat(portfolio).hasSize(2);
        assertThat(portfolio)
                .extracting(PortfolioEntry::symbol)
                .containsExactlyInAnyOrder(APPLE_SYMBOL, MICROSOFT_SYMBOL);
    }

    @Test
    void given_no_completed_orders_when_get_portfolio_then_returns_empty() {
        // given
        given(portfolioSpiPort.findCompletedItemsByUserId(USER_ID)).willReturn(Collections.emptyList());

        // when
        var portfolio = getPortfolioService.getPortfolio(USER_ID);

        // then
        assertThat(portfolio).isEmpty();
        then(portfolioSpiPort).should().findCompletedItemsByUserId(USER_ID);
    }

    @Test
    void given_single_order_item_when_get_portfolio_then_average_price_equals_snapshot() {
        // given
        var items = List.of(
                new OrderItem(APPLE_SYMBOL, TEN_SHARES, APPLE_PRICE_FIRST)
        );
        given(portfolioSpiPort.findCompletedItemsByUserId(USER_ID)).willReturn(items);

        // when
        var portfolio = getPortfolioService.getPortfolio(USER_ID);

        // then
        assertThat(portfolio).hasSize(1);
        assertThat(portfolio.getFirst().averagePrice()).isEqualByComparingTo(APPLE_PRICE_FIRST);
        assertThat(portfolio.getFirst().totalQuantity()).isEqualTo(TEN_SHARES);
    }
}
