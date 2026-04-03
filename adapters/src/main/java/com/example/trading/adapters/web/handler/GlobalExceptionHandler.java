package com.example.trading.adapters.web.handler;

import com.example.trading.adapters.web.dto.ApiError;
import com.example.trading.core.exception.AssetNotFoundException;
import com.example.trading.core.exception.DuplicateSymbolException;
import com.example.trading.core.exception.InvalidOrderException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidOrderException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidOrder(InvalidOrderException ex, WebRequest request) {
        return buildError("invalid-order", "Invalid Order", HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateSymbolException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleDuplicateSymbol(DuplicateSymbolException ex, WebRequest request) {
        return buildError("duplicate-symbol", "Duplicate Symbol", HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(AssetNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleAssetNotFound(AssetNotFoundException ex, WebRequest request) {
        return buildError("asset-not-found", "Asset Not Found", HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
        var details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return buildError("validation-error", "Validation Failed", HttpStatus.BAD_REQUEST, details, request);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleGeneral(Exception ex, WebRequest request) {
        var correlationId = UUID.randomUUID().toString();
        log.error("Unhandled exception [correlationId={}]", correlationId, ex);

        return buildError("internal-error", "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Correlation ID: " + correlationId,
                request);
    }

    private ApiError buildError(String type, String title, HttpStatus status, String detail, WebRequest request) {
        return new ApiError(type, title, status.value(), detail, request.getDescription(false), Instant.now());
    }
}
