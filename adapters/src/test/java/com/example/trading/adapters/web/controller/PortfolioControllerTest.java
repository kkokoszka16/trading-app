package com.example.trading.adapters.web.controller;

import com.example.trading.adapters.web.handler.GlobalExceptionHandler;
import com.example.trading.adapters.web.mapper.PortfolioWebMapper;
import com.example.trading.core.model.PortfolioEntry;
import com.example.trading.usecases.api.GetPortfolioApiPort;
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

@WebMvcTest(PortfolioController.class)
@Import({GlobalExceptionHandler.class, PortfolioControllerTest.MapperConfig.class})
class PortfolioControllerTest {

    @TestConfiguration
    static class MapperConfig {
        @Bean
        public PortfolioWebMapper portfolioWebMapper() {
            return new PortfolioWebMapper() {
                @Override
                public com.example.trading.adapters.web.dto.PortfolioResponse toResponse(PortfolioEntry entry) {
                    return new com.example.trading.adapters.web.dto.PortfolioResponse(
                            entry.symbol(), entry.totalQuantity(), entry.averagePrice()
                    );
                }

                @Override
                public List<com.example.trading.adapters.web.dto.PortfolioResponse> toResponseList(List<PortfolioEntry> entries) {
                    return entries.stream().map(this::toResponse).toList();
                }
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GetPortfolioApiPort getPortfolioApiPort;

    @Test
    void given_portfolio_exists_when_get_portfolio_then_returns_200() throws Exception {
        // given
        var entries = List.of(
                new PortfolioEntry("AAPL", 30, new BigDecimal("156.67"))
        );
        given(getPortfolioApiPort.getPortfolio("user-1")).willReturn(entries);

        // when / then
        mockMvc.perform(get("/portfolio/user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].symbol").value("AAPL"))
                .andExpect(jsonPath("$[0].totalQuantity").value(30));
    }

    @Test
    void given_empty_portfolio_when_get_portfolio_then_returns_empty_list() throws Exception {
        // given
        given(getPortfolioApiPort.getPortfolio("user-1")).willReturn(Collections.emptyList());

        // when / then
        mockMvc.perform(get("/portfolio/user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
