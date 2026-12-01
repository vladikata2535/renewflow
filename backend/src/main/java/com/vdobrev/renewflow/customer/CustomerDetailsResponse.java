package com.vdobrev.renewflow.customer;

import com.vdobrev.renewflow.contract.ContractResponse;
import com.vdobrev.renewflow.renewal.RenewalSummaryResponse;
import java.util.List;

record CustomerDetailsResponse(
        CustomerSummaryResponse customer,
        List<ContractResponse> contracts,
        List<RenewalSummaryResponse> renewals) {
}
