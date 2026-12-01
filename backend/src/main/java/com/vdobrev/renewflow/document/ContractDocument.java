package com.vdobrev.renewflow.document;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractDocument(
        String contractNumber,
        LocalDate issueDate,
        Party customer,
        Terms terms,
        String agentName) {

    public record Party(String fullName, String customerNumber, String phoneNumber, String email, String segment) {
    }

    public record Terms(
            String planName,
            String offerName,
            int dataGb,
            int minutes,
            int durationMonths,
            BigDecimal monthlyPrice,
            int discountPercent,
            BigDecimal effectiveMonthlyPrice,
            LocalDate startDate,
            LocalDate endDate) {
    }
}
