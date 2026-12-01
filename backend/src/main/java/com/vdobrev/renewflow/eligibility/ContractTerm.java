package com.vdobrev.renewflow.eligibility;

import com.vdobrev.renewflow.contract.ContractStatus;
import java.time.LocalDate;

public record ContractTerm(ContractStatus status, LocalDate endDate) {
}
