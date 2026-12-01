package com.vdobrev.renewflow.eligibility;

import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.TODAY;
import static org.assertj.core.api.Assertions.assertThat;

import com.vdobrev.renewflow.contract.ContractStatus;
import org.junit.jupiter.api.Test;

class UnpaidBalanceRuleTest {

    private static final ContractTerm CONTRACT = new ContractTerm(ContractStatus.ACTIVE, TODAY.plusDays(20));

    private final UnpaidBalanceRule rule = new UnpaidBalanceRule();

    @Test
    void acceptsCustomerWithoutUnpaidBalance() {
        var reason = rule.check(EligibilityFixtures.context(CONTRACT, false, false));

        assertThat(reason).isEmpty();
    }

    @Test
    void rejectsCustomerWithUnpaidBalance() {
        var reason = rule.check(EligibilityFixtures.context(CONTRACT, true, false));

        assertThat(reason).map(IneligibilityReason::code).contains(ReasonCode.UNPAID_BALANCE);
    }
}
