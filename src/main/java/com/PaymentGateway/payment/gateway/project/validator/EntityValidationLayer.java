package com.PaymentGateway.payment.gateway.project.validator;

import com.PaymentGateway.payment.gateway.project.dto.TransactionRequest;
import com.PaymentGateway.payment.gateway.project.entity.Merchant;
import com.PaymentGateway.payment.gateway.project.exception.ValidationException;
import com.PaymentGateway.payment.gateway.project.repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EntityValidationLayer implements ValidationLayer {
    
    private final MerchantRepository merchantRepository;
    
    @Override
    public void validate(TransactionRequest request, Long merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId)
            .orElseThrow(() -> new ValidationException(
                "ENTITY_NOT_FOUND",
                "Merchant not found",
                "entity",
                403
            ));
        
        if (!merchant.getActive()) {
            throw new ValidationException(
                "ENTITY_INACTIVE",
                "Merchant account is inactive",
                "entity",
                403,
                List.of(new ValidationException.ErrorDetail("merchant", "status", "account is inactive"))
            );
        }
        
        if (!"approved".equals(merchant.getKycStatus())) {
            throw new ValidationException(
                "ENTITY_KYC_NOT_APPROVED",
                "Merchant KYC is not approved",
                "entity",
                403,
                List.of(new ValidationException.ErrorDetail("merchant", "kyc_status", 
                    "KYC must be approved to process transactions"))
            );
        }
    }
    
    @Override
    public int getOrder() {
        return 2;
    }
    
    @Override
    public String getLayerName() {
        return "entity";
    }
}
