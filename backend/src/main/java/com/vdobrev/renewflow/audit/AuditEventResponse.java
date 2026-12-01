package com.vdobrev.renewflow.audit;

import java.time.Instant;
import java.util.Map;

record AuditEventResponse(
        Long id,
        String actor,
        AuditAction action,
        String entityType,
        String entityId,
        Map<String, Object> details,
        Instant occurredAt) {
}
