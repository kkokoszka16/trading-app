package com.example.trading.usecases.service;

import com.example.trading.core.model.Asset;
import com.example.trading.usecases.api.ListAssetsApiPort;
import com.example.trading.usecases.spi.AssetSpiPort;

import java.util.List;

public class ListAssetsService implements ListAssetsApiPort {

    private final AssetSpiPort assetSpiPort;

    public ListAssetsService(AssetSpiPort assetSpiPort) {
        this.assetSpiPort = assetSpiPort;
    }

    @Override
    public List<Asset> listAvailableAssets() {
        return assetSpiPort.findAll();
    }
}
