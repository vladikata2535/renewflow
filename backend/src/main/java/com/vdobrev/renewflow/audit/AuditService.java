package com.vdobrev.renewflow.audit;

import com.vdobrev.renewflow.common.PageResponse;
import java.time.Clock;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
class AuditService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "occurredAt", "id");

    private final AuditEventRepository events;
    private final AuditEventMapper mapper;
    private final Clock clock;

    AuditService(AuditEventRepository events, AuditEventMapper mapper, Clock clock) {
        this.events = events;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String actor, AuditAction action, String entityType, Object entityId,
            Map<String, Object> details) {
        events.save(new AuditEvent(actor, action, entityType, String.valueOf(entityId), details, clock.instant()));
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditEventResponse> search(AuditSearch search, int page, int size) {
        var result = events.findAll(AuditEventSpecifications.matching(search), PageRequest.of(page, size, NEWEST_FIRST));
        return PageResponse.from(result, mapper::toResponse);
    }
}
