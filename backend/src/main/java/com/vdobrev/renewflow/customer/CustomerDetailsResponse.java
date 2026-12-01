package com.vdobrev.renewflow.customer;

import com.vdobrev.renewflow.contract.ContractResponse;
import java.util.List;

record CustomerDetailsResponse(CustomerSummaryResponse customer, List<ContractResponse> contracts) {
}
