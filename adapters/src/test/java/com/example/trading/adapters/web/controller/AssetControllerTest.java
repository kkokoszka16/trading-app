package com.example.trading.adapters.web.controller;

import com.example.trading.adapters.web.handler.GlobalExceptionHandler;
import com.example.trading.adapters.web.mapper.AssetWebMapper;
import com.example.trading.core.model.Asset;
import com.example.trading.usecases.api.ListAssetsApiPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssetController.class)
@Import({GlobalExceptionHandler.class, AssetControllerTest.MapperConfig.class})
class AssetControllerTest {

    @TestConfiguration
    static class MapperConfig {
        @Bean
        public AssetWebMapper assetWebMapper() {
            return new AssetWebMapper() {
                @Override
                public com.example.trading.adapters.web.dto.AssetResponse toResponse(Asset asset) {
                    return new com.example.trading.adapters.web.dto.AssetResponse(
                            asset.symbol(), asset.name(), asset.price()
                    );
                }

                @Override
                public List<com.example.trading.adapters.web.dto.AssetResponse> toResponseList(List<Asset> assets) {
                    return assets.stream().map(this::toResponse).toList();
                }
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ListAssetsApiPort listAssetsApiPort;

    @Test
    void given_assets_exist_when_get_assets_then_returns_200() throws Exception {
        // given
        var assets = List.of(
                new Asset("AAPL", "Apple Inc.", new BigDecimal("178.50")),
                new Asset("MSFT", "Microsoft Corporation", new BigDecimal("378.90"))
        );
        given(listAssetsApiPort.listAvailableAssets()).willReturn(assets);

        // when / then
        mockMvc.perform(get("/assets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].symbol").value("AAPL"))
                .andExpect(jsonPath("$[0].name").value("Apple Inc."))
                .andExpect(jsonPath("$[1].symbol").value("MSFT"));
    }

    @Test
    void given_no_assets_when_get_assets_then_returns_empty_list() throws Exception {
        // given
        given(listAssetsApiPort.listAvailableAssets()).willReturn(Collections.emptyList());

        // when / then
        mockMvc.perform(get("/assets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
