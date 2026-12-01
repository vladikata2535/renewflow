package com.vdobrev.renewflow.renewal;

import static com.vdobrev.renewflow.renewal.RenewalStatus.CANCELLED;
import static com.vdobrev.renewflow.renewal.RenewalStatus.DRAFT;
import static com.vdobrev.renewflow.renewal.RenewalStatus.PENDING_SIGNATURE;
import static com.vdobrev.renewflow.renewal.RenewalStatus.SIGNED;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class RenewalTransitions {

    private static final Map<RenewalStatus, Set<RenewalStatus>> ALLOWED = Map.of(
            DRAFT, EnumSet.of(PENDING_SIGNATURE, CANCELLED),
            PENDING_SIGNATURE, EnumSet.of(PENDING_SIGNATURE, SIGNED, CANCELLED),
            SIGNED, EnumSet.noneOf(RenewalStatus.class),
            CANCELLED, EnumSet.noneOf(RenewalStatus.class));

    private RenewalTransitions() {
    }

    static boolean isAllowed(RenewalStatus from, RenewalStatus to) {
        return ALLOWED.get(from).contains(to);
    }

    static void require(RenewalStatus from, RenewalStatus to) {
        if (!isAllowed(from, to)) {
            throw new InvalidStateTransitionException(from, to);
        }
    }

    static List<RenewalAction> allowedActions(RenewalStatus status) {
        return Arrays.stream(RenewalAction.values())
                .filter(action -> isAllowed(status, action.targetStatus()))
                .toList();
    }
}
