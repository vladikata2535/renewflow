package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import java.util.Map;

class InvalidStateTransitionException extends BusinessException {

    InvalidStateTransitionException(RenewalStatus from, RenewalStatus to) {
        super(ErrorCode.INVALID_STATE_TRANSITION,
                "A renewal in status %s cannot move to %s".formatted(from, to),
                Map.of("currentStatus", from, "targetStatus", to));
    }
}
