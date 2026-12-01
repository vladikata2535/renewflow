package com.vdobrev.renewflow.audit;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

final class AuditEventSpecifications {

    private AuditEventSpecifications() {
    }

    static Specification<AuditEvent> matching(AuditSearch search) {
        var specifications = new ArrayList<Specification<AuditEvent>>();
        if (search.actor() != null && !search.actor().isBlank()) {
            specifications.add(actorIs(search.actor().strip()));
        }
        if (search.action() != null) {
            specifications.add(actionIs(search.action()));
        }
        if (search.from() != null) {
            specifications.add(occurredAtOrAfter(search.from()));
        }
        if (search.to() != null) {
            specifications.add(occurredBefore(search.to()));
        }
        return Specification.allOf(specifications);
    }

    private static Specification<AuditEvent> actorIs(String actor) {
        return (root, query, builder) ->
                builder.equal(builder.lower(root.get("actor")), actor.toLowerCase(Locale.ROOT));
    }

    private static Specification<AuditEvent> actionIs(AuditAction action) {
        return (root, query, builder) -> builder.equal(root.get("action"), action);
    }

    private static Specification<AuditEvent> occurredAtOrAfter(Instant from) {
        return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("occurredAt"), from);
    }

    private static Specification<AuditEvent> occurredBefore(Instant to) {
        return (root, query, builder) -> builder.lessThan(root.get("occurredAt"), to);
    }
}
