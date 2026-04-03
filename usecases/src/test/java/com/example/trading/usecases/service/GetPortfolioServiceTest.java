package com.example.trading.usecases.service;

import com.example.trading.core.model.OrderItem;
import com.example.trading.core.model.PortfolioEntry;
import com.example.trading.core.service.PortfolioCalculator;
import com.example.trading.usecases.spi.PortfolioSpiPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class GetPortfolioServiceTest {

    @Mock
    private PortfolioSpiPort portfolioSpiPort;

    @Spy
    private PortfolioCalculator portfolioCalculator = new PortfolioCalculator();

    @InjectMocks
    private GetPortfolioService getPortfolioService;

    @Test
    void given_completed_orders_when_get_portfolio_then_returns_aggregated() {
        // given
        var items = List.of(
                new OrderItem("AAPL", 10, new BigDecimal("150.00")),
                new OrderItem("AAPL", 20, new BigDecimal("160.00"))
        );
        given(portfolioSpiPort.findCompletedItemsByUserId("user-1")).willReturn(items);

        // when
        var result = getPortfolioService.getPortfolio("user-1");

        // then
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().symbol()).isEqualTo("AAPL");
        assertThat(result.getFirst().totalQuantity()).isEqualTo(30);
    }

    @Test
    void given_no_orders_when_get_portfolio_then_returns_empty_list() {
        // given
        given(portfolioSpiPort.findCompletedItemsByUserId("user-1")).willReturn(Collections.emptyList());

        // when
        var result = getPortfolioService.getPortfolio("user-1");

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void given_multiple_symbols_when_get_portfolio_then_returns_separate_entries() {
        // given
        var items = List.of(
                new OrderItem("AAPL", 10, new BigDecimal("150.00")),
                new OrderItem("MSFT", 5, new BigDecimal("378.90"))
        );
        given(portfolioSpiPort.findCompletedItemsByUserId("user-2")).willReturn(items);

        // when
        var result = getPortfolioService.getPortfolio("user-2");

        // then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(PortfolioEntry::symbol)
                .containsExactlyInAnyOrder("AAPL", "MSFT");
    }

    @Test
    void given_user_id_when_get_portfolio_then_delegates_to_spi_port() {
        // given
        given(portfolioSpiPort.findCompletedItemsByUserId("user-99")).willReturn(Collections.emptyList());

        // when
        getPortfolioService.getPortfolio("user-99");

        // then
        then(portfolioSpiPort).should().findCompletedItemsByUserId("user-99");
    }

    @Test
    void given_completed_orders_when_get_portfolio_then_delegates_to_calculator() {
        // given
        var items = List.of(new OrderItem("AAPL", 10, new BigDecimal("150.00")));
        given(portfolioSpiPort.findCompletedItemsByUserId("user-1")).willReturn(items);

        // when
        getPortfolioService.getPortfolio("user-1");

        // then
        then(portfolioCalculator).should().calculate(items);
    }
}
