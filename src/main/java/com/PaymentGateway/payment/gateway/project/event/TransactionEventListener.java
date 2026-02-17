package com.PaymentGateway.payment.gateway.project.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class TransactionEventListener {
    
    private final Map<String, Integer> retryCount = new ConcurrentHashMap<>();
    private static final int MAX_RETRIES = 3;
    private static final long[] RETRY_DELAYS = {1000, 5000, 30000};
    
    @Async
    @EventListener
    public void handleTransactionEvent(TransactionEvent event) {
        log.info("Received event: type={}, transactionId={}, eventId={}", 
            event.getEventType(), event.getTransactionId(), event.getEventId());
        
        try {
            simulateWebhookNotification(event);

            retryCount.remove(event.getEventId());
            
        } catch (Exception e) {
            log.error("Failed to process event {}: {}", event.getEventId(), e.getMessage());
            handleFailure(event, e);
        }
    }
    
    private void simulateWebhookNotification(TransactionEvent event) {
        log.info("WEBHOOK SIMULATION: Notifying merchant {} about {}", 
            event.getMerchantId(), event.getEventType());
        log.info("  Transaction ID: {}", event.getTransactionId());
        log.info("  Amount: {}", event.getAmount());
        log.info("  Event Data: {}", event.getData());
    }
    
    private void handleFailure(TransactionEvent event, Exception error) {
        int attempts = retryCount.getOrDefault(event.getEventId(), 0);
        
        if (attempts < MAX_RETRIES) {
            retryCount.put(event.getEventId(), attempts + 1);
            long delay = RETRY_DELAYS[attempts];
            
            log.warn("Scheduling retry {} for event {} after {}ms", 
                attempts + 1, event.getEventId(), delay);

            scheduleRetry(event, delay);
        } else {
            sendToDeadLetterQueue(event, error);
        }
    }
    
    private void scheduleRetry(TransactionEvent event, long delayMs) {
        new Thread(() -> {
            try {
                Thread.sleep(delayMs);
                handleTransactionEvent(event);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Retry interrupted for event {}", event.getEventId());
            }
        }).start();
    }
    
    private void sendToDeadLetterQueue(TransactionEvent event, Exception error) {
        log.error("Moving event {} to Dead Letter Queue after {} failed attempts", 
            event.getEventId(), MAX_RETRIES);
        log.error("  Event Type: {}", event.getEventType());
        log.error("  Transaction ID: {}", event.getTransactionId());
        log.error("  Last Error: {}", error.getMessage());
    }
}
