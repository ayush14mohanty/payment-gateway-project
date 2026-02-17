package com.PaymentGateway.payment.gateway.project.validator;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;
import com.PaymentGateway.payment.gateway.project.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class SchemaValidationLayer implements ValidationLayer {
    
    @Override
    public void validate(TransactionRequest request, Long merchantId) {
        List<ValidationException.ErrorDetail> errors = new ArrayList<>();

        if (request.getAmount() == null) {
            errors.add(new ValidationException.ErrorDetail("amount", "required", "is required"));
        } else if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add(new ValidationException.ErrorDetail("amount", "min_value", "must be greater than 0"));
        }

        if (request.getCurrency() == null || request.getCurrency().isBlank()) {
            errors.add(new ValidationException.ErrorDetail("currency", "required", "is required"));
        } else if (!request.getCurrency().matches("^(INR|USD|EUR|GBP)$")) {
            errors.add(new ValidationException.ErrorDetail("currency", "enum", "must be one of: INR, USD, EUR, GBP"));
        }

        if (request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            errors.add(new ValidationException.ErrorDetail("payment_method", "required", "is required"));
        } else if (!request.getPaymentMethod().matches("^(upi|credit_card|debit_card|net_banking)$")) {
            errors.add(new ValidationException.ErrorDetail("payment_method", "enum", 
                "must be one of: upi, credit_card, debit_card, net_banking"));
        }

        if (request.getReferenceId() == null || request.getReferenceId().isBlank()) {
            errors.add(new ValidationException.ErrorDetail("reference_id", "required", "is required"));
        } else if (request.getReferenceId().length() > 100) {
            errors.add(new ValidationException.ErrorDetail("reference_id", "max_length", 
                "must not exceed 100 characters"));
        }

        if (request.getCustomer() == null) {
            errors.add(new ValidationException.ErrorDetail("customer", "required", "is required"));
        } else {
            if (request.getCustomer().getEmail() == null || request.getCustomer().getEmail().isBlank()) {
                errors.add(new ValidationException.ErrorDetail("customer.email", "required", "is required"));
            } else if (!request.getCustomer().getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                errors.add(new ValidationException.ErrorDetail("customer.email", "format", 
                    "must be a valid email address"));
            }
            
            if (request.getCustomer().getPhone() == null || request.getCustomer().getPhone().isBlank()) {
                errors.add(new ValidationException.ErrorDetail("customer.phone", "required", "is required"));
            } else if (!request.getCustomer().getPhone().matches("^\\+91[0-9]{10}$")) {
                errors.add(new ValidationException.ErrorDetail("customer.phone", "format", 
                    "must be a valid Indian phone number"));
            }
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException(
                "SCHEMA_VALIDATION_FAILED",
                "Request schema validation failed",
                "schema",
                400,
                errors
            );
        }
    }
    
    @Override
    public int getOrder() {
        return 1;
    }
    
    @Override
    public String getLayerName() {
        return "schema";
    }
}
