package com.PaymentGateway.payment.gateway.project.validator;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;
import com.PaymentGateway.payment.gateway.project.exception.ValidationException;
import com.PaymentGateway.payment.gateway.project.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RiskValidationLayer implements ValidationLayer {
    
    private final TransactionRepository transactionRepository;
    
    private static final long VELOCITY_LIMIT = 10;
    private static final long VELOCITY_WINDOW_SECONDS = 300;
    
    @Override
    public void validate(TransactionRequest request, Long merchantId) {
        Instant windowStart = Instant.now().minusSeconds(VELOCITY_WINDOW_SECONDS);
        
        long recentTransactionCount = transactionRepository
            .countByMerchantIdAndCreatedAtAfter(merchantId, windowStart);
        
        if (recentTransactionCount >= VELOCITY_LIMIT) {
            throw new ValidationException(
                "RISK_VELOCITY_EXCEEDED",
                "Too many transactions in short time period",
                "risk",
                429,
                List.of(new ValidationException.ErrorDetail("rate_limit", "velocity", 
                    String.format("Maximum %d transactions allowed per %d seconds", 
                        VELOCITY_LIMIT, VELOCITY_WINDOW_SECONDS)))
            );
        }
    }
    
    @Override
    public int getOrder() {
        return 5;
    }
    
    @Override
    public String getLayerName() {
        return "risk";
    }
}
