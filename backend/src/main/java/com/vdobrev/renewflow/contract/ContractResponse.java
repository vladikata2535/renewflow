package com.vdobrev.renewflow.contract;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractResponse(
        Long id,
        String planCode,
        String planName,
        LocalDate startDate,
        LocalDate endDate,
        ContractStatus status,
        BigDecimal monthlyPrice) {
}
