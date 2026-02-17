package com.PaymentGateway.payment.gateway.project.validator;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;

public interface ValidationLayer {
    /**
     * Validates the transaction request
     * @param request the transaction request
     * @param merchantId the authenticated merchant ID
     * @throws ValidationException if validation fails
     */
    void validate(TransactionRequest request, Long merchantId);
    
    /**
     * Returns the order in which this layer should execute
     * Lower numbers execute first
     */
    int getOrder();
    
    /**
     * Returns the name of this validation layer
     */
    String getLayerName();
}
