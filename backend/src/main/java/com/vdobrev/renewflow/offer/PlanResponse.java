package com.vdobrev.renewflow.offer;

import java.math.BigDecimal;

record PlanResponse(
        Long id,
        String code,
        String name,
        BigDecimal monthlyPrice,
        int dataGb,
        int minutes,
        String description) {
}
