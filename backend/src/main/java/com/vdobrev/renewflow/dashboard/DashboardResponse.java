package com.vdobrev.renewflow.dashboard;

import com.vdobrev.renewflow.renewal.RenewalStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

record DashboardResponse(
        LocalDate from,
        LocalDate to,
        Totals totals,
        List<DailyCount> perDay,
        List<OfferCount> perOffer,
        List<StatusCount> perStatus) {

    record Totals(long created, long signed, long cancelled, long open, BigDecimal conversionPercent) {
    }

    record DailyCount(LocalDate date, long created, long signed, long cancelled) {
    }

    record OfferCount(String offerName, long count) {
    }

    record StatusCount(RenewalStatus status, long count) {
    }
}
