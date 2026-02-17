package com.PaymentGateway.payment.gateway.project.validator;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class ComplianceValidationLayer implements ValidationLayer {
    
    private static final BigDecimal COMPLIANCE_THRESHOLD = new BigDecimal("200000"); // 2 lakhs
    
    @Override
    public void validate(TransactionRequest request, Long merchantId) {
        if (request.getAmount().compareTo(COMPLIANCE_THRESHOLD) > 0) {
            log.warn("COMPLIANCE FLAG: Transaction for merchantId={} amount={} exceeds threshold of {}",
                merchantId, request.getAmount(), COMPLIANCE_THRESHOLD);
        }
    }
    
    @Override
    public int getOrder() {
        return 4;
    }
    
    @Override
    public String getLayerName() {
        return "compliance";
    }
    
    public boolean shouldFlag(BigDecimal amount) {
        return amount.compareTo(COMPLIANCE_THRESHOLD) > 0;
    }
}
