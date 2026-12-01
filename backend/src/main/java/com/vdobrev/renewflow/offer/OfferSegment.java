package com.vdobrev.renewflow.offer;

import com.vdobrev.renewflow.customer.CustomerSegment;
import java.util.Set;

public enum OfferSegment {
    CONSUMER,
    SOHO,
    ALL;

    static Set<OfferSegment> applicableTo(CustomerSegment segment) {
        return switch (segment) {
            case CONSUMER -> Set.of(CONSUMER, ALL);
            case SOHO -> Set.of(SOHO, ALL);
        };
    }
}
