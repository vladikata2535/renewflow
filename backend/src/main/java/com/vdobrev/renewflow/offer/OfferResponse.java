package com.vdobrev.renewflow.offer;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OfferResponse(
        Long id,
        String name,
        Long planId,
        String planCode,
        String planName,
        int dataGb,
        int minutes,
        int durationMonths,
        BigDecimal monthlyPrice,
        int discountPercent,
        BigDecimal effectiveMonthlyPrice,
        OfferSegment segment,
        boolean active,
        LocalDate validFrom,
        LocalDate validTo) {
}
