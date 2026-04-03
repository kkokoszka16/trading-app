package com.example.trading.usecases.service;

import com.example.trading.core.model.Asset;
import com.example.trading.usecases.spi.AssetSpiPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class ListAssetsServiceTest {

    @Mock
    private AssetSpiPort assetSpiPort;

    @InjectMocks
    private ListAssetsService listAssetsService;

    @Test
    void given_assets_exist_when_list_then_returns_all() {
        // given
        var assets = List.of(
                new Asset("AAPL", "Apple Inc.", new BigDecimal("178.50")),
                new Asset("MSFT", "Microsoft Corporation", new BigDecimal("378.90"))
        );
        given(assetSpiPort.findAll()).willReturn(assets);

        // when
        var result = listAssetsService.listAvailableAssets();

        // then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Asset::symbol).containsExactly("AAPL", "MSFT");
    }

    @Test
    void given_no_assets_when_list_then_returns_empty() {
        // given
        given(assetSpiPort.findAll()).willReturn(Collections.emptyList());

        // when
        var result = listAssetsService.listAvailableAssets();

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void given_single_asset_when_list_then_returns_one() {
        // given
        var asset = new Asset("BTC", "Bitcoin", new BigDecimal("45000.00"));
        given(assetSpiPort.findAll()).willReturn(List.of(asset));

        // when
        var result = listAssetsService.listAvailableAssets();

        // then
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().symbol()).isEqualTo("BTC");
    }

    @Test
    void given_assets_when_list_then_delegates_to_spi_port() {
        // given
        given(assetSpiPort.findAll()).willReturn(Collections.emptyList());

        // when
        listAssetsService.listAvailableAssets();

        // then
        then(assetSpiPort).should().findAll();
    }

    @Test
    void given_assets_when_list_then_returns_exact_list_from_spi() {
        // given
        var assets = List.of(
                new Asset("AAPL", "Apple Inc.", new BigDecimal("178.50")),
                new Asset("MSFT", "Microsoft Corporation", new BigDecimal("378.90"))
        );
        given(assetSpiPort.findAll()).willReturn(assets);

        // when
        var result = listAssetsService.listAvailableAssets();

        // then
        assertThat(result).isSameAs(assets);
    }
}
