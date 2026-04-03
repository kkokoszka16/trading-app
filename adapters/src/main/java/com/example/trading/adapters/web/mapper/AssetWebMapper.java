package com.example.trading.adapters.web.mapper;

import com.example.trading.adapters.web.dto.AssetResponse;
import com.example.trading.core.model.Asset;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssetWebMapper {

    AssetResponse toResponse(Asset asset);

    List<AssetResponse> toResponseList(List<Asset> assets);
}
