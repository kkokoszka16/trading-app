package com.example.trading.core.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssetTest {

    @Test
    void given_valid_params_when_create_asset_then_success() {
        // given
        var symbol = "AAPL";
        var name = "Apple Inc.";
        var price = new BigDecimal("178.50");

        // when
        var asset = new Asset(symbol, name, price);

        // then
        assertThat(asset.symbol()).isEqualTo(symbol);
        assertThat(asset.name()).isEqualTo(name);
        assertThat(asset.price()).isEqualByComparingTo(price);
    }

    @Test
    void given_null_symbol_when_create_asset_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Asset(null, "name", BigDecimal.TEN))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Symbol");
    }

    @Test
    void given_null_name_when_create_asset_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Asset("SYM", null, BigDecimal.TEN))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Name");
    }

    @Test
    void given_null_price_when_create_asset_then_throws_npe() {
        // when / then
        assertThatThrownBy(() -> new Asset("SYM", "name", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Price");
    }

    @Test
    void given_negative_price_when_create_asset_then_throws_exception() {
        // when / then
        assertThatThrownBy(() -> new Asset("SYM", "name", new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void given_zero_price_when_create_asset_then_throws_exception() {
        // when / then
        assertThatThrownBy(() -> new Asset("SYM", "name", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @ParameterizedTest(name = "{index}: price={0} is valid")
    @ValueSource(strings = {"0.01", "1", "999999.99"})
    void given_positive_price_when_create_asset_then_success(String priceValue) {
        // given
        var price = new BigDecimal(priceValue);

        // when
        var asset = new Asset("SYM", "name", price);

        // then
        assertThat(asset.price()).isEqualByComparingTo(price);
    }

    @Test
    void given_same_values_when_create_two_assets_then_equal() {
        // given
        var price = new BigDecimal("100.00");

        // when
        var first = new Asset("AAPL", "Apple", price);
        var second = new Asset("AAPL", "Apple", price);

        // then
        assertThat(first).isEqualTo(second);
    }

    @ParameterizedTest(name = "{index}: price={0} is invalid")
    @ValueSource(strings = {"-0.01", "-100", "-999999.99"})
    void given_various_negative_prices_when_create_asset_then_throws_exception(String priceValue) {
        // when / then
        assertThatThrownBy(() -> new Asset("SYM", "name", new BigDecimal(priceValue)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }
}
