package com.PaymentGateway.payment.gateway.project.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEvent {
    
    @Builder.Default
    private String eventId = UUID.randomUUID().toString();
    
    private String eventType;
    
    private String transactionId;
    
    private Long merchantId;
    
    private BigDecimal amount;
    
    @Builder.Default
    private Instant timestamp = Instant.now();
    
    private Map<String, Object> data;
    
    private boolean critical;
    
    public static TransactionEvent authorized(String transactionId, Long merchantId, BigDecimal amount, Map<String, Object> data) {
        return TransactionEvent.builder()
            .eventType("transaction.authorized")
            .transactionId(transactionId)
            .merchantId(merchantId)
            .amount(amount)
            .data(data)
            .critical(true)
            .build();
    }
    
    public static TransactionEvent failed(String transactionId, Long merchantId, BigDecimal amount, Map<String, Object> data) {
        return TransactionEvent.builder()
            .eventType("transaction.failed")
            .transactionId(transactionId)
            .merchantId(merchantId)
            .amount(amount)
            .data(data)
            .critical(true)
            .build();
    }
    
    public static TransactionEvent flagged(String transactionId, Long merchantId, BigDecimal amount, Map<String, Object> data) {
        return TransactionEvent.builder()
            .eventType("transaction.flagged")
            .transactionId(transactionId)
            .merchantId(merchantId)
            .amount(amount)
            .data(data)
            .critical(false)
            .build();
    }
    
    public static TransactionEvent processing(String transactionId, Long merchantId, BigDecimal amount, Map<String, Object> data) {
        return TransactionEvent.builder()
            .eventType("transaction.processing")
            .transactionId(transactionId)
            .merchantId(merchantId)
            .amount(amount)
            .data(data)
            .critical(false)
            .build();
    }
}
