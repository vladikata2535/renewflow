package com.vdobrev.renewflow.renewal;

import java.util.EnumSet;
import java.util.Set;

public enum RenewalStatus {
    DRAFT,
    PENDING_SIGNATURE,
    SIGNED,
    CANCELLED;

    public static final Set<RenewalStatus> OPEN = EnumSet.of(DRAFT, PENDING_SIGNATURE);
}
