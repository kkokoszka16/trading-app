package com.example.trading.adapters.cache;

import com.example.trading.core.model.Asset;
import com.example.trading.usecases.spi.AssetSpiPort;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@Primary
public class CachedAssetRepository implements AssetSpiPort {

    private final AssetSpiPort delegate;

    public CachedAssetRepository(AssetSpiPort delegate) {
        this.delegate = delegate;
    }

    @Override
    @Cacheable(value = "assets", unless = "#result.isEmpty()")
    public List<Asset> findAll() {
        return delegate.findAll();
    }

    @Override
    @Cacheable(value = "asset", key = "#symbol", unless = "#result == null")
    public Optional<Asset> findBySymbol(String symbol) {
        return delegate.findBySymbol(symbol);
    }
}
