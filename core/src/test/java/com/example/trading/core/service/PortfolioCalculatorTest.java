package com.example.trading.core.service;

import com.example.trading.core.model.OrderItem;
import com.example.trading.core.model.PortfolioEntry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PortfolioCalculatorTest {

    private final PortfolioCalculator portfolioCalculator = new PortfolioCalculator();

    @Test
    void given_multiple_orders_same_symbol_when_calculate_then_weighted_average() {
        // given
        var items = List.of(
                new OrderItem("AAPL", 10, new BigDecimal("150.00")),
                new OrderItem("AAPL", 20, new BigDecimal("160.00"))
        );

        // when
        var result = portfolioCalculator.calculate(items);

        // then
        assertThat(result).hasSize(1);
        var entry = result.getFirst();
        assertThat(entry.symbol()).isEqualTo("AAPL");
        assertThat(entry.totalQuantity()).isEqualTo(30);
        assertThat(entry.averagePrice()).isEqualByComparingTo(new BigDecimal("156.67"));
    }

    @Test
    void given_single_order_when_calculate_then_exact_price() {
        // given
        var items = List.of(new OrderItem("MSFT", 5, new BigDecimal("378.90")));

        // when
        var result = portfolioCalculator.calculate(items);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.getFirst())
                .extracting(PortfolioEntry::symbol, PortfolioEntry::totalQuantity, PortfolioEntry::averagePrice)
                .containsExactly("MSFT", 5, new BigDecimal("378.90"));
    }

    @Test
    void given_empty_items_when_calculate_then_empty_list() {
        // when
        var result = portfolioCalculator.calculate(Collections.emptyList());

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void given_null_items_when_calculate_then_empty_list() {
        // when
        var result = portfolioCalculator.calculate(null);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void given_multiple_symbols_when_calculate_then_separate_entries() {
        // given
        var items = List.of(
                new OrderItem("AAPL", 10, new BigDecimal("150.00")),
                new OrderItem("MSFT", 5, new BigDecimal("378.90")),
                new OrderItem("AAPL", 5, new BigDecimal("155.00"))
        );

        // when
        var result = portfolioCalculator.calculate(items);

        // then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(PortfolioEntry::symbol)
                .containsExactlyInAnyOrder("AAPL", "MSFT");
    }

    @Test
    void given_multiple_symbols_when_calculate_then_each_has_correct_totals() {
        // given
        var items = List.of(
                new OrderItem("AAPL", 10, new BigDecimal("150.00")),
                new OrderItem("MSFT", 5, new BigDecimal("378.90")),
                new OrderItem("AAPL", 5, new BigDecimal("155.00"))
        );

        // when
        var result = portfolioCalculator.calculate(items);

        // then
        var appleEntry = result.stream()
                .filter(e -> e.symbol().equals("AAPL"))
                .findFirst()
                .orElseThrow();

        assertThat(appleEntry.totalQuantity()).isEqualTo(15);
        assertThat(appleEntry.averagePrice()).isEqualByComparingTo(new BigDecimal("151.67"));

        var msftEntry = result.stream()
                .filter(e -> e.symbol().equals("MSFT"))
                .findFirst()
                .orElseThrow();

        assertThat(msftEntry.totalQuantity()).isEqualTo(5);
        assertThat(msftEntry.averagePrice()).isEqualByComparingTo(new BigDecimal("378.90"));
    }

    @Test
    void given_same_price_multiple_items_when_calculate_then_average_equals_price() {
        // given
        var price = new BigDecimal("100.00");
        var items = List.of(
                new OrderItem("AAPL", 10, price),
                new OrderItem("AAPL", 20, price),
                new OrderItem("AAPL", 30, price)
        );

        // when
        var result = portfolioCalculator.calculate(items);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().totalQuantity()).isEqualTo(60);
        assertThat(result.getFirst().averagePrice()).isEqualByComparingTo(price);
    }

    @Test
    void given_three_distinct_symbols_when_calculate_then_three_entries() {
        // given
        var items = List.of(
                new OrderItem("AAPL", 10, new BigDecimal("150.00")),
                new OrderItem("MSFT", 5, new BigDecimal("378.90")),
                new OrderItem("GOOG", 3, new BigDecimal("2800.00"))
        );

        // when
        var result = portfolioCalculator.calculate(items);

        // then
        assertThat(result).hasSize(3);
        assertThat(result)
                .extracting(PortfolioEntry::symbol)
                .containsExactlyInAnyOrder("AAPL", "MSFT", "GOOG");
    }

    @Test
    void given_single_quantity_one_when_calculate_then_price_equals_snapshot() {
        // given
        var items = List.of(new OrderItem("BTC", 1, new BigDecimal("45000.50")));

        // when
        var result = portfolioCalculator.calculate(items);

        // then
        assertThat(result.getFirst().totalQuantity()).isEqualTo(1);
        assertThat(result.getFirst().averagePrice()).isEqualByComparingTo(new BigDecimal("45000.50"));
    }
}
