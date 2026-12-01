package com.vdobrev.renewflow.offer;

import java.util.Map;

public record OfferChangedEvent(Type type, Long offerId, String actor, Map<String, Object> details) {

    public OfferChangedEvent {
        details = Map.copyOf(details);
    }

    public enum Type {
        CREATED,
        UPDATED,
        ACTIVATED,
        DEACTIVATED
    }
}
