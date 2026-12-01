package com.vdobrev.renewflow.eligibility;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.lang.Nullable;

public record EligibilityContext(
        @Nullable ContractTerm contractInScope,
        boolean hasUnpaidBalance,
        boolean hasOpenRenewal,
        LocalDate today) {

    Optional<ContractTerm> contract() {
        return Optional.ofNullable(contractInScope);
    }
}
