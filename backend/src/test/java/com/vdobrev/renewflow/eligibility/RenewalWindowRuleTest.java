package com.vdobrev.renewflow.eligibility;

import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.PROPERTIES;
import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.TODAY;
import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.activeContractEndingIn;
import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.contractExpired;
import static org.assertj.core.api.Assertions.assertThat;

import com.vdobrev.renewflow.contract.ContractStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RenewalWindowRuleTest {

    private final RenewalWindowRule rule = new RenewalWindowRule(PROPERTIES);

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 30, 60})
    void acceptsActiveContractEndingWithinTheWindow(int days) {
        var reason = rule.check(activeContractEndingIn(days));

        assertThat(reason).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {61, 120, 700})
    void rejectsActiveContractEndingAfterTheWindow(int days) {
        var reason = rule.check(activeContractEndingIn(days));

        assertThat(reason).map(IneligibilityReason::code).contains(ReasonCode.CONTRACT_NOT_IN_RENEWAL_WINDOW);
        assertThat(reason).map(IneligibilityReason::message).hasValueSatisfying(
                message -> assertThat(message).contains(TODAY.plusDays(days).toString()).contains("60 days"));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 45, 90})
    void acceptsContractThatExpiredWithinTheGracePeriod(int daysAgo) {
        var reason = rule.check(contractExpired(daysAgo));

        assertThat(reason).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {91, 200})
    void rejectsContractThatExpiredBeforeTheGracePeriod(int daysAgo) {
        var reason = rule.check(contractExpired(daysAgo));

        assertThat(reason).map(IneligibilityReason::code).contains(ReasonCode.CONTRACT_EXPIRED_TOO_LONG_AGO);
    }

    @Test
    void treatsActiveContractPastItsEndDateLikeAnExpiredOne() {
        var overdue = EligibilityFixtures.context(new ContractTerm(ContractStatus.ACTIVE, TODAY.minusDays(120)),
                false, false);

        var reason = rule.check(overdue);

        assertThat(reason).map(IneligibilityReason::code).contains(ReasonCode.CONTRACT_EXPIRED_TOO_LONG_AGO);
    }

    @Test
    void rejectsCustomerWithoutRenewableContract() {
        var reason = rule.check(EligibilityFixtures.context(null, false, false));

        assertThat(reason).map(IneligibilityReason::code).contains(ReasonCode.NO_RENEWABLE_CONTRACT);
    }
}
