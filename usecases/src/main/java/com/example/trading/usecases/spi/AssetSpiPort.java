package com.example.trading.usecases.spi;

import com.example.trading.core.model.Asset;

import java.util.List;
import java.util.Optional;

public interface AssetSpiPort {

    List<Asset> findAll();

    Optional<Asset> findBySymbol(String symbol);
}
