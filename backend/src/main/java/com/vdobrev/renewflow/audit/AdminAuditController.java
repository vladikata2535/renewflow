package com.vdobrev.renewflow.audit;

import com.vdobrev.renewflow.common.DateRange;
import com.vdobrev.renewflow.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Admin: audit log")
@RequestMapping("/api/v1/admin/audit-events")
class AdminAuditController {

    private final AuditService auditService;
    private final Clock clock;

    AdminAuditController(AuditService auditService, Clock clock) {
        this.auditService = auditService;
        this.clock = clock;
    }

    @GetMapping
    PageResponse<AuditEventResponse> search(
            @RequestParam(required = false) @Nullable @Size(max = 50) String actor,
            @RequestParam(required = false) @Nullable AuditAction action,
            @RequestParam(required = false) @Nullable LocalDate from,
            @RequestParam(required = false) @Nullable LocalDate to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        DateRange.requireOrdered(from, to);
        var search = new AuditSearch(actor, action, DateRange.startOf(from, clock), DateRange.endOf(to, clock));
        return auditService.search(search, page, size);
    }
}
