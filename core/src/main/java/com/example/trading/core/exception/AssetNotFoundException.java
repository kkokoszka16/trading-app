package com.example.trading.core.exception;

public class AssetNotFoundException extends RuntimeException {

    public AssetNotFoundException(String symbol) {
        super("Asset not found: " + symbol);
    }
}
