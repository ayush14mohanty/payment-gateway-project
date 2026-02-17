package com.PaymentGateway.payment.gateway.project.validator;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;
import com.PaymentGateway.payment.gateway.project.entity.Merchant;
import com.PaymentGateway.payment.gateway.project.entity.PaymentMethodLimit;
import com.PaymentGateway.payment.gateway.project.exception.ValidationException;
import com.PaymentGateway.payment.gateway.project.repository.MerchantRepository;
import com.PaymentGateway.payment.gateway.project.repository.PaymentMethodLimitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BusinessRulesValidationLayer implements ValidationLayer {
    
    private final MerchantRepository merchantRepository;
    private final PaymentMethodLimitRepository paymentMethodLimitRepository;
    
    @Override
    public void validate(TransactionRequest request, Long merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow();

        if (merchant.getPerTransactionLimit() != null && 
            request.getAmount().compareTo(merchant.getPerTransactionLimit()) > 0) {
            throw new ValidationException(
                "RULE_TRANSACTION_LIMIT_EXCEEDED",
                "Transaction amount exceeds merchant's per-transaction limit",
                "business_rules",
                422,
                List.of(new ValidationException.ErrorDetail("amount", "max_limit", 
                    String.format("must not exceed %s", merchant.getPerTransactionLimit())))
            );
        }

        PaymentMethodLimit methodLimit = paymentMethodLimitRepository
            .findByMerchantIdAndPaymentMethod(merchantId, request.getPaymentMethod())
            .orElse(null);
        
        if (methodLimit != null) {
            if (!methodLimit.getEnabled()) {
                throw new ValidationException(
                    "RULE_PAYMENT_METHOD_DISABLED",
                    "Payment method is not enabled for this merchant",
                    "business_rules",
                    422,
                    List.of(new ValidationException.ErrorDetail("payment_method", "enabled", 
                        "is not enabled for your account"))
                );
            }
            
            if (request.getAmount().compareTo(methodLimit.getMinAmount()) < 0) {
                throw new ValidationException(
                    "RULE_AMOUNT_TOO_LOW",
                    "Amount is below minimum for this payment method",
                    "business_rules",
                    422,
                    List.of(new ValidationException.ErrorDetail("amount", "min_amount", 
                        String.format("must be at least %s for %s", methodLimit.getMinAmount(), request.getPaymentMethod())))
                );
            }
            
            if (request.getAmount().compareTo(methodLimit.getMaxAmount()) > 0) {
                throw new ValidationException(
                    "RULE_AMOUNT_TOO_HIGH",
                    "Amount exceeds maximum for this payment method",
                    "business_rules",
                    422,
                    List.of(new ValidationException.ErrorDetail("amount", "max_amount", 
                        String.format("must not exceed %s for %s", methodLimit.getMaxAmount(), request.getPaymentMethod())))
                );
            }
        }

        if (methodLimit == null) {
            BigDecimal defaultMax = new BigDecimal("500000"); // 5 lakhs
            if (request.getAmount().compareTo(defaultMax) > 0) {
                throw new ValidationException(
                    "RULE_DEFAULT_LIMIT_EXCEEDED",
                    "Amount exceeds default limit",
                    "business_rules",
                    422,
                    List.of(new ValidationException.ErrorDetail("amount", "max_amount", 
                        String.format("must not exceed %s", defaultMax)))
                );
            }
        }
    }
    
    @Override
    public int getOrder() {
        return 3;
    }
    
    @Override
    public String getLayerName() {
        return "business_rules";
    }
}
