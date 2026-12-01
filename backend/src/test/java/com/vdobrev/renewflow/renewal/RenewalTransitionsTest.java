package com.vdobrev.renewflow.renewal;

import static com.vdobrev.renewflow.renewal.RenewalStatus.CANCELLED;
import static com.vdobrev.renewflow.renewal.RenewalStatus.DRAFT;
import static com.vdobrev.renewflow.renewal.RenewalStatus.PENDING_SIGNATURE;
import static com.vdobrev.renewflow.renewal.RenewalStatus.SIGNED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RenewalTransitionsTest {

    @ParameterizedTest
    @CsvSource({
            "DRAFT, PENDING_SIGNATURE",
            "DRAFT, CANCELLED",
            "PENDING_SIGNATURE, PENDING_SIGNATURE",
            "PENDING_SIGNATURE, SIGNED",
            "PENDING_SIGNATURE, CANCELLED"
    })
    void allowsLifecycleTransitions(RenewalStatus from, RenewalStatus to) {
        assertThatNoException().isThrownBy(() -> RenewalTransitions.require(from, to));
    }

    @ParameterizedTest
    @CsvSource({
            "DRAFT, SIGNED",
            "DRAFT, DRAFT",
            "PENDING_SIGNATURE, DRAFT",
            "SIGNED, CANCELLED",
            "SIGNED, PENDING_SIGNATURE",
            "SIGNED, SIGNED",
            "CANCELLED, SIGNED",
            "CANCELLED, PENDING_SIGNATURE",
            "CANCELLED, CANCELLED"
    })
    void rejectsTransitionsOutsideTheLifecycle(RenewalStatus from, RenewalStatus to) {
        assertThatThrownBy(() -> RenewalTransitions.require(from, to))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.errorCode()).isEqualTo(ErrorCode.INVALID_STATE_TRANSITION);
                    assertThat(e.properties()).containsEntry("currentStatus", from).containsEntry("targetStatus", to);
                });
    }

    @Test
    void offersGenerateAndCancelForDraft() {
        assertThat(RenewalTransitions.allowedActions(DRAFT))
                .containsExactly(RenewalAction.GENERATE_DOCUMENT, RenewalAction.CANCEL);
    }

    @Test
    void offersRegenerateSignAndCancelWhilePendingSignature() {
        assertThat(RenewalTransitions.allowedActions(PENDING_SIGNATURE))
                .containsExactly(RenewalAction.GENERATE_DOCUMENT, RenewalAction.SIGN, RenewalAction.CANCEL);
    }

    @Test
    void offersNoActionsForFinishedRenewals() {
        assertThat(RenewalTransitions.allowedActions(SIGNED)).isEmpty();
        assertThat(RenewalTransitions.allowedActions(CANCELLED)).isEmpty();
    }
}
