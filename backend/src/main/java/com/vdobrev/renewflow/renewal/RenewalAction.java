package com.vdobrev.renewflow.renewal;

public enum RenewalAction {
    GENERATE_DOCUMENT(RenewalStatus.PENDING_SIGNATURE),
    SIGN(RenewalStatus.SIGNED),
    CANCEL(RenewalStatus.CANCELLED);

    private final RenewalStatus targetStatus;

    RenewalAction(RenewalStatus targetStatus) {
        this.targetStatus = targetStatus;
    }

    RenewalStatus targetStatus() {
        return targetStatus;
    }
}
