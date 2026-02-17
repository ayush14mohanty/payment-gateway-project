package com.PaymentGateway.payment.gateway.project.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    
    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than 0")
    private BigDecimal amount;
    
    @NotBlank(message = "currency is required")
    @Pattern(regexp = "^(INR|USD|EUR|GBP)$", message = "currency must be one of: INR, USD, EUR, GBP")
    private String currency;
    
    @NotBlank(message = "payment_method is required")
    @Pattern(regexp = "^(upi|credit_card|debit_card|net_banking)$", 
             message = "payment_method must be one of: upi, credit_card, debit_card, net_banking")
    private String paymentMethod;
    
    @NotBlank(message = "reference_id is required")
    @Size(max = 100, message = "reference_id must not exceed 100 characters")
    private String referenceId;
    
    @NotNull(message = "customer is required")
    @Valid
    private CustomerInfo customer;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerInfo {
        @NotBlank(message = "customer.email is required")
        @Email(message = "customer.email must be a valid email address")
        private String email;
        
        @NotBlank(message = "customer.phone is required")
        @Pattern(regexp = "^\\+91[0-9]{10}$", message = "customer.phone must be a valid Indian phone number")
        private String phone;
    }
}
