package com.example.trading.core.exception;

public class DuplicateSymbolException extends RuntimeException {

    public DuplicateSymbolException(String symbol) {
        super("Duplicate symbol in order: " + symbol);
    }
}
