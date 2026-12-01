package com.vdobrev.renewflow.eligibility;

import java.util.Optional;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
class UnpaidBalanceRule implements EligibilityRule {

    @Override
    public Optional<IneligibilityReason> check(EligibilityContext context) {
        if (!context.hasUnpaidBalance()) {
            return Optional.empty();
        }
        return Optional.of(new IneligibilityReason(ReasonCode.UNPAID_BALANCE,
                "The customer has an unpaid balance that must be settled first"));
    }
}
