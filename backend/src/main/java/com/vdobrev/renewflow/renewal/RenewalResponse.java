package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.contract.ContractResponse;
import com.vdobrev.renewflow.offer.OfferResponse;
import java.time.Instant;
import java.util.List;

public record RenewalResponse(
        Long id,
        RenewalStatus status,
        RenewalCustomer customer,
        ContractResponse previousContract,
        OfferResponse offer,
        String createdByUsername,
        String createdByName,
        Instant createdAt,
        String contractNumber,
        boolean documentAvailable,
        Instant documentGeneratedAt,
        Instant signedAt,
        Instant cancelledAt,
        String cancelReason,
        ContractResponse newContract,
        List<RenewalAction> allowedActions) {
}
