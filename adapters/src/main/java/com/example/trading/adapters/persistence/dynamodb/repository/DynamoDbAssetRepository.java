package com.example.trading.adapters.persistence.dynamodb.repository;

import com.example.trading.adapters.persistence.dynamodb.entity.AssetEntity;
import com.example.trading.adapters.persistence.dynamodb.mapper.AssetEntityMapper;
import com.example.trading.core.model.Asset;
import com.example.trading.usecases.spi.AssetSpiPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DynamoDbAssetRepository implements AssetSpiPort {

    private final DynamoDbTable<AssetEntity> assetTable;

    private final AssetEntityMapper assetEntityMapper;

    @Override
    public List<Asset> findAll() {
        return assetTable.scan().items().stream()
                .map(assetEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Asset> findBySymbol(String symbol) {
        var key = Key.builder()
                .partitionValue(symbol)
                .build();

        var entity = assetTable.getItem(key);

        return Optional.ofNullable(entity)
                .map(assetEntityMapper::toDomain);
    }

    public void saveAsset(Asset asset) {
        assetTable.putItem(assetEntityMapper.toEntity(asset));
    }
}
