package com.example.trading.adapters.persistence.dynamodb.mapper;

import com.example.trading.adapters.persistence.dynamodb.entity.AssetEntity;
import com.example.trading.core.model.Asset;

public class AssetEntityMapper {

    public Asset toDomain(AssetEntity entity) {
        return new Asset(
                entity.getSymbol(),
                entity.getName(),
                entity.getPrice()
        );
    }

    public AssetEntity toEntity(Asset asset) {
        return AssetEntity.builder()
                .symbol(asset.symbol())
                .name(asset.name())
                .price(asset.price())
                .build();
    }
}
