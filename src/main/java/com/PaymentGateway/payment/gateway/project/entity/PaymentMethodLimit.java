package com.PaymentGateway.payment.gateway.project.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_method_limits")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodLimit {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long merchantId;
    
    @Column(nullable = false)
    private String paymentMethod;
    
    @Column(nullable = false)
    private BigDecimal minAmount;
    
    @Column(nullable = false)
    private BigDecimal maxAmount;
    
    @Column(nullable = false)
    private Boolean enabled;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
    private Instant updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
