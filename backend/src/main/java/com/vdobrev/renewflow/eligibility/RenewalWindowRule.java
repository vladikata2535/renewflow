package com.vdobrev.renewflow.eligibility;

import com.vdobrev.renewflow.common.RenewflowProperties;
import com.vdobrev.renewflow.contract.ContractStatus;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
class RenewalWindowRule implements EligibilityRule {

    private final int renewalWindowDays;
    private final int expiredGraceDays;

    RenewalWindowRule(RenewflowProperties properties) {
        this.renewalWindowDays = properties.eligibility().renewalWindowDays();
        this.expiredGraceDays = properties.eligibility().expiredGraceDays();
    }

    @Override
    public Optional<IneligibilityReason> check(EligibilityContext context) {
        return context.contract()
                .map(contract -> checkTerm(contract, context.today()))
                .orElseGet(() -> Optional.of(new IneligibilityReason(ReasonCode.NO_RENEWABLE_CONTRACT,
                        "The customer has no active or recently expired contract")));
    }

    private Optional<IneligibilityReason> checkTerm(ContractTerm contract, LocalDate today) {
        var endDate = contract.endDate();
        var stillRunning = contract.status() == ContractStatus.ACTIVE && !endDate.isBefore(today);
        if (stillRunning && endDate.isAfter(today.plusDays(renewalWindowDays))) {
            return Optional.of(new IneligibilityReason(ReasonCode.CONTRACT_NOT_IN_RENEWAL_WINDOW,
                    "The contract ends on %s, more than %d days from today".formatted(endDate, renewalWindowDays)));
        }
        if (!stillRunning && endDate.isBefore(today.minusDays(expiredGraceDays))) {
            return Optional.of(new IneligibilityReason(ReasonCode.CONTRACT_EXPIRED_TOO_LONG_AGO,
                    "The contract expired on %s, more than %d days ago".formatted(endDate, expiredGraceDays)));
        }
        return Optional.empty();
    }
}
