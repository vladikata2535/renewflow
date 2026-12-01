package com.vdobrev.renewflow.eligibility;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class EligibilityController {

    private final EligibilityService eligibilityService;

    EligibilityController(EligibilityService eligibilityService) {
        this.eligibilityService = eligibilityService;
    }

    @GetMapping("/api/v1/customers/{customerId}/eligibility")
    EligibilityResponse eligibility(@PathVariable Long customerId) {
        return eligibilityService.check(customerId);
    }
}
