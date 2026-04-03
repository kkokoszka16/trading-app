package com.example.trading.usecases.api;

import com.example.trading.core.model.Asset;

import java.util.List;

public interface ListAssetsApiPort {

    List<Asset> listAvailableAssets();
}
