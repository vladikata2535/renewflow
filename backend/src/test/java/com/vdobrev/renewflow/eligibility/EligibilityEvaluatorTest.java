package com.vdobrev.renewflow.eligibility;

import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.PROPERTIES;
import static com.vdobrev.renewflow.eligibility.EligibilityFixtures.TODAY;
import static org.assertj.core.api.Assertions.assertThat;

import com.vdobrev.renewflow.contract.ContractStatus;
import java.util.List;
import org.junit.jupiter.api.Test;

class EligibilityEvaluatorTest {

    private final EligibilityEvaluator evaluator = new EligibilityEvaluator(List.of(
            new RenewalWindowRule(PROPERTIES), new UnpaidBalanceRule(), new OpenRenewalRule()));

    @Test
    void reportsEligibleWhenEveryRulePasses() {
        var result = evaluator.evaluate(EligibilityFixtures.activeContractEndingIn(30));

        assertThat(result.eligible()).isTrue();
        assertThat(result.reasons()).isEmpty();
    }

    @Test
    void collectsEveryFailingReasonInsteadOfStoppingAtTheFirst() {
        var context = EligibilityFixtures.context(
                new ContractTerm(ContractStatus.ACTIVE, TODAY.plusDays(200)), true, true);

        var result = evaluator.evaluate(context);

        assertThat(result.eligible()).isFalse();
        assertThat(result.reasons()).extracting(IneligibilityReason::code).containsExactly(
                ReasonCode.CONTRACT_NOT_IN_RENEWAL_WINDOW, ReasonCode.UNPAID_BALANCE, ReasonCode.RENEWAL_IN_PROGRESS);
    }

    @Test
    void reportsSingleReasonWhenOnlyOneRuleFails() {
        var context = EligibilityFixtures.context(new ContractTerm(ContractStatus.EXPIRED, TODAY.minusDays(10)),
                true, false);

        var result = evaluator.evaluate(context);

        assertThat(result.reasons()).extracting(IneligibilityReason::code).containsExactly(ReasonCode.UNPAID_BALANCE);
    }
}
