package com.vdobrev.renewflow.eligibility;

import java.util.List;

public record EligibilityResult(List<IneligibilityReason> reasons) {

    public EligibilityResult {
        reasons = List.copyOf(reasons);
    }

    public boolean eligible() {
        return reasons.isEmpty();
    }
}
