package com.PaymentGateway.payment.gateway.project.repository;

import com.PaymentGateway.payment.gateway.project.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Optional<Transaction> findByTransactionId(String transactionId);
    
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.merchantId = :merchantId " +
           "AND t.createdAt >= :since")
    long countByMerchantIdAndCreatedAtAfter(Long merchantId, Instant since);
    
    List<Transaction> findByMerchantIdAndCreatedAtAfter(Long merchantId, Instant since);
}
