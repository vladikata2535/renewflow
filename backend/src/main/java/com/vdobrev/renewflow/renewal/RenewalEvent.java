package com.vdobrev.renewflow.renewal;

import java.util.Map;

public record RenewalEvent(Type type, Long renewalId, String actor, Map<String, Object> details) {

    public RenewalEvent {
        details = Map.copyOf(details);
    }

    public enum Type {
        CREATED,
        DOCUMENT_GENERATED,
        SIGNED,
        CANCELLED
    }
}
