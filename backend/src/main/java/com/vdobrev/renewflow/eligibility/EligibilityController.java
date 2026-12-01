package com.vdobrev.renewflow.eligibility;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Customers")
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
