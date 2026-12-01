package com.vdobrev.renewflow.renewal;

import java.time.LocalDate;

record RenewalTerm(LocalDate startDate, LocalDate endDate) {

    static RenewalTerm following(LocalDate previousEndDate, int durationMonths, LocalDate today) {
        var startDate = previousEndDate.isBefore(today) ? today : previousEndDate.plusDays(1);
        return new RenewalTerm(startDate, startDate.plusMonths(durationMonths).minusDays(1));
    }
}
