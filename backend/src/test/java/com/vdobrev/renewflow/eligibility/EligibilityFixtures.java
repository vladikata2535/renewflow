package com.vdobrev.renewflow.eligibility;

import com.vdobrev.renewflow.common.RenewflowProperties;
import com.vdobrev.renewflow.contract.ContractStatus;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

final class EligibilityFixtures {

    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T09:00:00Z"), ZoneOffset.UTC);
    static final LocalDate TODAY = LocalDate.now(CLOCK);
    static final RenewflowProperties PROPERTIES = new RenewflowProperties(
            new RenewflowProperties.Jwt("unit-test-jwt-secret-0123456789abcdef", "renewflow",
                    Duration.ofMinutes(15), Duration.ofDays(7)),
            new RenewflowProperties.Eligibility(60, 90),
            new RenewflowProperties.Documents(Path.of("build-documents")));

    private EligibilityFixtures() {
    }

    static EligibilityContext activeContractEndingIn(int days) {
        return context(new ContractTerm(ContractStatus.ACTIVE, TODAY.plusDays(days)), false, false);
    }

    static EligibilityContext contractExpired(int daysAgo) {
        return context(new ContractTerm(ContractStatus.EXPIRED, TODAY.minusDays(daysAgo)), false, false);
    }

    static EligibilityContext context(ContractTerm contract, boolean hasUnpaidBalance, boolean hasOpenRenewal) {
        return new EligibilityContext(contract, hasUnpaidBalance, hasOpenRenewal, TODAY);
    }
}
