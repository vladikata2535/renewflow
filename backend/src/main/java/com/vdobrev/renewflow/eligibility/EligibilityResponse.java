package com.vdobrev.renewflow.eligibility;

import com.vdobrev.renewflow.contract.ContractResponse;
import com.vdobrev.renewflow.offer.OfferResponse;
import java.util.List;

record EligibilityResponse(
        boolean eligible,
        List<IneligibilityReason> reasons,
        ContractResponse contractInScope,
        List<OfferResponse> offers) {
}
