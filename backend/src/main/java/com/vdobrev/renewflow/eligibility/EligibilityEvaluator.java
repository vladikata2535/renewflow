package com.vdobrev.renewflow.eligibility;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class EligibilityEvaluator {

    private final List<EligibilityRule> rules;

    EligibilityEvaluator(List<EligibilityRule> rules) {
        this.rules = List.copyOf(rules);
    }

    EligibilityResult evaluate(EligibilityContext context) {
        var reasons = rules.stream()
                .map(rule -> rule.check(context))
                .flatMap(Optional::stream)
                .toList();
        return new EligibilityResult(reasons);
    }
}
