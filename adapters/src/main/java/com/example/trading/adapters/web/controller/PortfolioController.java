package com.example.trading.adapters.web.controller;

import com.example.trading.adapters.web.dto.PortfolioResponse;
import com.example.trading.adapters.web.mapper.PortfolioWebMapper;
import com.example.trading.usecases.api.GetPortfolioApiPort;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/portfolio")
@RequiredArgsConstructor
public class PortfolioController {

    private final GetPortfolioApiPort getPortfolioApiPort;
    private final PortfolioWebMapper portfolioWebMapper;

    @GetMapping("/{userId}")
    public List<PortfolioResponse> getUserPortfolio(@PathVariable String userId) {
        var entries = getPortfolioApiPort.getPortfolio(userId);
        return portfolioWebMapper.toResponseList(entries);
    }
}
