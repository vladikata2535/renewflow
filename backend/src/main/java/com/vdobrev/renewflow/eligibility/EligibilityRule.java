package com.vdobrev.renewflow.eligibility;

import java.util.Optional;

interface EligibilityRule {

    Optional<IneligibilityReason> check(EligibilityContext context);
}
