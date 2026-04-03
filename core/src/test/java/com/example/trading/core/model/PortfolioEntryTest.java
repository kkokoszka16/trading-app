package com.example.trading.core.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PortfolioEntryTest {

    @Test
    void given_valid_params_when_create_portfolio_entry_then_success() {
        // given
        var symbol = "AAPL";
        var totalQuantity = 15;
        var averagePrice = new BigDecimal("165.25");

        // when
        var entry = new PortfolioEntry(symbol, totalQuantity, averagePrice);

        // then
        assertThat(entry.symbol()).isEqualTo(symbol);
        assertThat(entry.totalQuantity()).isEqualTo(totalQuantity);
        assertThat(entry.averagePrice()).isEqualByComparingTo(averagePrice);
    }

    @Test
    void given_null_symbol_when_create_portfolio_entry_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new PortfolioEntry(null, 10, BigDecimal.TEN))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Symbol");
    }

    @Test
    void given_null_average_price_when_create_portfolio_entry_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new PortfolioEntry("AAPL", 10, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Average price");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void given_non_positive_quantity_when_create_portfolio_entry_then_stores_value(int quantity) {
        // when
        var entry = new PortfolioEntry("AAPL", quantity, BigDecimal.TEN);

        // then
        assertThat(entry.totalQuantity()).isEqualTo(quantity);
    }

    @Test
    void given_same_values_when_create_two_entries_then_equal() {
        // given
        var price = new BigDecimal("100.00");

        // when
        var first = new PortfolioEntry("AAPL", 10, price);
        var second = new PortfolioEntry("AAPL", 10, price);

        // then
        assertThat(first).isEqualTo(second);
    }

    @Test
    void given_different_symbols_when_create_two_entries_then_not_equal() {
        // given
        var price = new BigDecimal("100.00");

        // when
        var first = new PortfolioEntry("AAPL", 10, price);
        var second = new PortfolioEntry("MSFT", 10, price);

        // then
        assertThat(first).isNotEqualTo(second);
    }
}
