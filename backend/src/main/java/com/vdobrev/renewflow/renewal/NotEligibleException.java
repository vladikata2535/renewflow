package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import com.vdobrev.renewflow.eligibility.IneligibilityReason;
import java.util.List;
import java.util.Map;

class NotEligibleException extends BusinessException {

    NotEligibleException(List<IneligibilityReason> reasons) {
        super(ErrorCode.NOT_ELIGIBLE, "The customer is not eligible for a renewal", Map.of("reasons", reasons));
    }
}
