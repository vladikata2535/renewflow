package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.document.ContractDocument;
import java.time.LocalDate;

final class RenewalDocuments {

    private RenewalDocuments() {
    }

    static ContractDocument describe(RenewalRequest renewal, String contractNumber, LocalDate today) {
        var customer = renewal.getCustomer();
        var offer = renewal.getOffer();
        var plan = offer.getPlan();
        var term = RenewalTerm.following(renewal.getPreviousContract().getEndDate(), offer.getDurationMonths(), today);
        return new ContractDocument(
                contractNumber,
                today,
                new ContractDocument.Party(
                        customer.getFullName(),
                        customer.getCustomerNumber(),
                        customer.getPhoneNumber(),
                        customer.getEmail(),
                        customer.getSegment().name()),
                new ContractDocument.Terms(
                        plan.getName(),
                        offer.getName(),
                        plan.getDataGb(),
                        plan.getMinutes(),
                        offer.getDurationMonths(),
                        offer.getMonthlyPrice(),
                        offer.getDiscountPercent(),
                        offer.getEffectiveMonthlyPrice(),
                        term.startDate(),
                        term.endDate()),
                renewal.getCreatedBy().getFullName());
    }
}
