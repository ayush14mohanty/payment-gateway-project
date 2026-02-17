package com.PaymentGateway.payment.gateway.project.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionEventPublisher {
    
    private final ApplicationEventPublisher eventPublisher;
    private final AtomicInteger mailboxSize = new AtomicInteger(0);
    
    private static final int MAX_MAILBOX_SIZE = 100;
    
    public void publish(TransactionEvent event) {
        int currentSize = mailboxSize.get();

        if (currentSize >= MAX_MAILBOX_SIZE && !event.isCritical()) {
            log.warn("Mailbox full ({}), dropping non-critical event: {}", 
                currentSize, event.getEventType());
            return;
        }
        
        mailboxSize.incrementAndGet();
        
        log.info("Publishing event: type={}, transactionId={}, eventId={}", 
            event.getEventType(), event.getTransactionId(), event.getEventId());
        
        try {
            eventPublisher.publishEvent(event);
        } finally {
            mailboxSize.decrementAndGet();
        }
    }
    
    public int getMailboxSize() {
        return mailboxSize.get();
    }
}
