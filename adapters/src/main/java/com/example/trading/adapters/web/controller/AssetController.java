package com.example.trading.adapters.web.controller;

import com.example.trading.adapters.web.dto.AssetResponse;
import com.example.trading.adapters.web.mapper.AssetWebMapper;
import com.example.trading.usecases.api.ListAssetsApiPort;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/assets")
@RequiredArgsConstructor
public class AssetController {

    private final ListAssetsApiPort listAssetsApiPort;
    private final AssetWebMapper assetWebMapper;

    @GetMapping
    public List<AssetResponse> getAvailableAssets() {
        var assets = listAssetsApiPort.listAvailableAssets();
        return assetWebMapper.toResponseList(assets);
    }
}
