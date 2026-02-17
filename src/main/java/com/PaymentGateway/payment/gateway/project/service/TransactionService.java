package com.PaymentGateway.payment.gateway.project.service;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;
import com.PaymentGateway.payment.gateway.project.entity.Merchant;
import com.PaymentGateway.payment.gateway.project.entity.Transaction;
import com.PaymentGateway.payment.gateway.project.event.TransactionEvent;
import com.PaymentGateway.payment.gateway.project.event.TransactionEventPublisher;
import com.PaymentGateway.payment.gateway.project.exception.ValidationException;
import com.PaymentGateway.payment.gateway.project.repository.MerchantRepository;
import com.PaymentGateway.payment.gateway.project.repository.TransactionRepository;
import com.PaymentGateway.payment.gateway.project.validator.ComplianceValidationLayer;
import com.PaymentGateway.payment.gateway.project.validator.ValidationLayer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final MerchantRepository merchantRepository;
    private final List<ValidationLayer> validationLayers;
    private final ComplianceValidationLayer complianceLayer;
    private final TransactionEventPublisher eventPublisher;
    
    @Transactional
    public Transaction processTransaction(TransactionRequest request, String apiKey, String idempotencyKey) {
        log.info("Processing transaction: referenceId={}, amount={}, method={}", 
            request.getReferenceId(), request.getAmount(), request.getPaymentMethod());

        if (idempotencyKey != null) {
            Transaction existing = transactionRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
            if (existing != null) {
                log.info("Duplicate request detected, returning existing transaction: {}", 
                    existing.getTransactionId());
                return existing;
            }
        }

        Merchant merchant = merchantRepository.findByApiKey(apiKey)
            .orElseThrow(() -> new ValidationException(
                "AUTH_INVALID_API_KEY",
                "Invalid API key",
                "authentication",
                403
            ));
        
        Long merchantId = merchant.getId();

        List<ValidationLayer> sortedLayers = validationLayers.stream()
            .sorted(Comparator.comparingInt(ValidationLayer::getOrder))
            .toList();
        
        for (ValidationLayer layer : sortedLayers) {
            log.debug("Running validation layer: {}", layer.getLayerName());
            layer.validate(request, merchantId);
        }

        boolean shouldFlag = complianceLayer.shouldFlag(request.getAmount());

        Transaction transaction = Transaction.builder()
            .transactionId("txn_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12))
            .merchantId(merchantId)
            .amount(request.getAmount())
            .currency(request.getCurrency())
            .paymentMethod(request.getPaymentMethod())
            .referenceId(request.getReferenceId())
            .customerEmail(request.getCustomer().getEmail())
            .customerPhone(request.getCustomer().getPhone())
            .status("processing")
            .idempotencyKey(idempotencyKey)
            .complianceFlagged(shouldFlag)
            .build();
        
        transaction = transactionRepository.save(transaction);
        
        log.info("Transaction created: id={}, status={}, flagged={}", 
            transaction.getTransactionId(), transaction.getStatus(), shouldFlag);

        Map<String, Object> eventData = Map.of(
            "payment_method", request.getPaymentMethod(),
            "customer_email", request.getCustomer().getEmail(),
            "reference_id", request.getReferenceId()
        );
        
        eventPublisher.publish(TransactionEvent.processing(
            transaction.getTransactionId(),
            merchantId,
            request.getAmount(),
            eventData
        ));
        
        if (shouldFlag) {
            eventPublisher.publish(TransactionEvent.flagged(
                transaction.getTransactionId(),
                merchantId,
                request.getAmount(),
                Map.of("reason", "Amount exceeds compliance threshold")
            ));
        }

        transaction.setStatus("authorized");
        transaction = transactionRepository.save(transaction);
        
        eventPublisher.publish(TransactionEvent.authorized(
            transaction.getTransactionId(),
            merchantId,
            request.getAmount(),
            eventData
        ));
        
        return transaction;
    }
    
    @Transactional
    public void handleFailedTransaction(TransactionRequest request, Long merchantId, 
                                       ValidationException error) {

        Transaction transaction = Transaction.builder()
            .transactionId("txn_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12))
            .merchantId(merchantId)
            .amount(request.getAmount())
            .currency(request.getCurrency())
            .paymentMethod(request.getPaymentMethod())
            .referenceId(request.getReferenceId())
            .customerEmail(request.getCustomer() != null ? request.getCustomer().getEmail() : null)
            .customerPhone(request.getCustomer() != null ? request.getCustomer().getPhone() : null)
            .status("failed")
            .failureReason(error.getCode())
            .layer(error.getLayer())
            .build();
        
        transaction = transactionRepository.save(transaction);

        eventPublisher.publish(TransactionEvent.failed(
            transaction.getTransactionId(),
            merchantId,
            request.getAmount(),
            Map.of(
                "error_code", error.getCode(),
                "error_layer", error.getLayer(),
                "error_message", error.getMessage()
            )
        ));
    }
}
