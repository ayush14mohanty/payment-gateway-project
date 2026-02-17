package com.PaymentGateway.payment.gateway.project.repository;

import com.PaymentGateway.payment.gateway.project.entity.PaymentMethodLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentMethodLimitRepository extends JpaRepository<PaymentMethodLimit, Long> {
    
    Optional<PaymentMethodLimit> findByMerchantIdAndPaymentMethod(Long merchantId, String paymentMethod);
}
