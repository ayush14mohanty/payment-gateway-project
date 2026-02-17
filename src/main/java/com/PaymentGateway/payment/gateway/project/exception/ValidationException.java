package com.PaymentGateway.payment.gateway.project.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final String code;
    private final String layer;
    private final int httpStatus;
    private final List<ErrorDetail> details;
    
    public ValidationException(String code, String message, String layer, int httpStatus) {
        super(message);
        this.code = code;
        this.layer = layer;
        this.httpStatus = httpStatus;
        this.details = List.of();
    }
    
    public ValidationException(String code, String message, String layer, int httpStatus, List<ErrorDetail> details) {
        super(message);
        this.code = code;
        this.layer = layer;
        this.httpStatus = httpStatus;
        this.details = details;
    }
    
    @Getter
    public static class ErrorDetail {
        private final String field;
        private final String rule;
        private final String message;
        
        public ErrorDetail(String field, String rule, String message) {
            this.field = field;
            this.rule = rule;
            this.message = message;
        }
    }
}
