package com.PaymentGateway.payment.gateway.project.config;

import com.PaymentGateway.payment.gateway.project.entity.Merchant;
import com.PaymentGateway.payment.gateway.project.entity.PaymentMethodLimit;
import com.PaymentGateway.payment.gateway.project.repository.MerchantRepository;
import com.PaymentGateway.payment.gateway.project.repository.PaymentMethodLimitRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer {
    
    private final MerchantRepository merchantRepository;
    private final PaymentMethodLimitRepository paymentMethodLimitRepository;
    
    @PostConstruct
    public void init() {
        log.info("Initializing database with test data...");

        if (merchantRepository.count() == 0) {
            createTestMerchants();
        }
        
        log.info("Database initialization complete");
    }
    
    private void createTestMerchants() {

        Merchant merchant1 = Merchant.builder()
            .apiKey("test_key_12345")
            .businessName("Test Shop Ltd")
            .email("merchant@testshop.com")
            .active(true)
            .kycStatus("approved")
            .perTransactionLimit(new BigDecimal("100000"))
            .dailyLimit(new BigDecimal("1000000"))
            .build();
        merchant1 = merchantRepository.save(merchant1);
        log.info("Created merchant: {}", merchant1.getBusinessName());

        createPaymentMethodLimits(merchant1.getId());

        Merchant merchant2 = Merchant.builder()
            .apiKey("test_key_pending")
            .businessName("Pending KYC Shop")
            .email("pending@shop.com")
            .active(true)
            .kycStatus("pending")
            .perTransactionLimit(new BigDecimal("50000"))
            .build();
        merchantRepository.save(merchant2);
        log.info("Created merchant: {}", merchant2.getBusinessName());
        

        Merchant merchant3 = Merchant.builder()
            .apiKey("test_key_inactive")
            .businessName("Inactive Shop")
            .email("inactive@shop.com")
            .active(false)
            .kycStatus("approved")
            .perTransactionLimit(new BigDecimal("50000"))
            .build();
        merchantRepository.save(merchant3);
        log.info("Created merchant: {}", merchant3.getBusinessName());
    }
    
    private void createPaymentMethodLimits(Long merchantId) {
        List<PaymentMethodLimit> limits = Arrays.asList(
            PaymentMethodLimit.builder()
                .merchantId(merchantId)
                .paymentMethod("upi")
                .minAmount(new BigDecimal("1"))
                .maxAmount(new BigDecimal("100000"))
                .enabled(true)
                .build(),
            PaymentMethodLimit.builder()
                .merchantId(merchantId)
                .paymentMethod("credit_card")
                .minAmount(new BigDecimal("100"))
                .maxAmount(new BigDecimal("500000"))
                .enabled(true)
                .build(),
            PaymentMethodLimit.builder()
                .merchantId(merchantId)
                .paymentMethod("debit_card")
                .minAmount(new BigDecimal("100"))
                .maxAmount(new BigDecimal("200000"))
                .enabled(true)
                .build(),
            PaymentMethodLimit.builder()
                .merchantId(merchantId)
                .paymentMethod("net_banking")
                .minAmount(new BigDecimal("500"))
                .maxAmount(new BigDecimal("1000000"))
                .enabled(true)
                .build()
        );
        
        paymentMethodLimitRepository.saveAll(limits);
        log.info("Created payment method limits for merchant {}", merchantId);
    }
}
