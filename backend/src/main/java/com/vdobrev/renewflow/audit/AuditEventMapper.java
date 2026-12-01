package com.vdobrev.renewflow.audit;

import org.mapstruct.Mapper;

@Mapper
interface AuditEventMapper {

    AuditEventResponse toResponse(AuditEvent event);
}
