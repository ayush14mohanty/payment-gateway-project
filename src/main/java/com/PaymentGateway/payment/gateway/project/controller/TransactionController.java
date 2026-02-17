package com.PaymentGateway.payment.gateway.project.controller;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;
import com.PaymentGateway.payment.gateway.project.dto.TransactionResponse;
import com.PaymentGateway.payment.gateway.project.entity.Transaction;
import com.PaymentGateway.payment.gateway.project.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> createTransaction(
            @Valid @RequestBody TransactionRequest request,
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        
        log.info("Received transaction request: referenceId={}, apiKey={}***", 
            request.getReferenceId(), apiKey.substring(0, Math.min(8, apiKey.length())));
        
        Transaction transaction = transactionService.processTransaction(request, apiKey, idempotencyKey);
        
        TransactionResponse response = TransactionResponse.builder()
            .success(true)
            .data(TransactionResponse.TransactionData.builder()
                .transactionId(transaction.getTransactionId())
                .status(transaction.getStatus())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .paymentMethod(transaction.getPaymentMethod())
                .referenceId(transaction.getReferenceId())
                .build())
            .metadata(TransactionResponse.MetadataInfo.builder()
                .requestId("req_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8))
                .timestamp(Instant.now())
                .build())
            .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
