package com.PaymentGateway.payment.gateway.project.exception;

import com.PaymentGateway.payment.gateway.project.dto.TransactionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<TransactionResponse> handleValidationException(ValidationException ex) {
        log.error("Validation error: layer={}, code={}, message={}", 
            ex.getLayer(), ex.getCode(), ex.getMessage());
        
        List<TransactionResponse.ErrorDetail> errorDetails = ex.getDetails().stream()
            .map(detail -> TransactionResponse.ErrorDetail.builder()
                .field(detail.getField())
                .rule(detail.getRule())
                .message(detail.getMessage())
                .build())
            .toList();
        
        TransactionResponse response = TransactionResponse.builder()
            .success(false)
            .error(TransactionResponse.ErrorInfo.builder()
                .code(ex.getCode())
                .message(ex.getMessage())
                .layer(ex.getLayer())
                .details(errorDetails.isEmpty() ? null : errorDetails)
                .build())
            .metadata(TransactionResponse.MetadataInfo.builder()
                .requestId("req_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8))
                .timestamp(Instant.now())
                .build())
            .build();
        
        return ResponseEntity
            .status(ex.getHttpStatus())
            .body(response);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<TransactionResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex) {
        
        log.error("Schema validation failed: {}", ex.getMessage());
        
        List<TransactionResponse.ErrorDetail> errorDetails = new ArrayList<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errorDetails.add(TransactionResponse.ErrorDetail.builder()
                .field(error.getField())
                .rule("validation")
                .message(error.getDefaultMessage())
                .build());
        }
        
        TransactionResponse response = TransactionResponse.builder()
            .success(false)
            .error(TransactionResponse.ErrorInfo.builder()
                .code("SCHEMA_VALIDATION_FAILED")
                .message("Request validation failed")
                .layer("schema")
                .details(errorDetails)
                .build())
            .metadata(TransactionResponse.MetadataInfo.builder()
                .requestId("req_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8))
                .timestamp(Instant.now())
                .build())
            .build();
        
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(response);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<TransactionResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error: ", ex);
        
        TransactionResponse response = TransactionResponse.builder()
            .success(false)
            .error(TransactionResponse.ErrorInfo.builder()
                .code("INTERNAL_ERROR")
                .message("An unexpected error occurred")
                .layer("system")
                .build())
            .metadata(TransactionResponse.MetadataInfo.builder()
                .requestId("req_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8))
                .timestamp(Instant.now())
                .build())
            .build();
        
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(response);
    }
}
