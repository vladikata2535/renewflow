package com.vdobrev.renewflow.renewal;

import java.time.Instant;

public record RenewalSummaryResponse(
        Long id,
        RenewalStatus status,
        Long customerId,
        String customerNumber,
        String customerName,
        String offerName,
        String createdByName,
        Instant createdAt,
        String contractNumber) {
}
