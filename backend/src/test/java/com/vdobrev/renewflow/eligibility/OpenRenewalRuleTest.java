package com.vdobrev.renewflow.eligibility;

import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.TODAY;
import static org.assertj.core.api.Assertions.assertThat;

import com.vdobrev.renewflow.contract.ContractStatus;
import org.junit.jupiter.api.Test;

class OpenRenewalRuleTest {

    private static final ContractTerm CONTRACT = new ContractTerm(ContractStatus.ACTIVE, TODAY.plusDays(20));

    private final OpenRenewalRule rule = new OpenRenewalRule();

    @Test
    void acceptsCustomerWithoutRenewalInProgress() {
        var reason = rule.check(EligibilityFixtures.context(CONTRACT, false, false));

        assertThat(reason).isEmpty();
    }

    @Test
    void rejectsCustomerWithRenewalInProgress() {
        var reason = rule.check(EligibilityFixtures.context(CONTRACT, false, true));

        assertThat(reason).map(IneligibilityReason::code).contains(ReasonCode.RENEWAL_IN_PROGRESS);
    }
}
