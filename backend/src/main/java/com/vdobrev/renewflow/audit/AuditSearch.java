package com.vdobrev.renewflow.audit;

import java.time.Instant;
import org.springframework.lang.Nullable;

record AuditSearch(@Nullable String actor, @Nullable AuditAction action, @Nullable Instant from, @Nullable Instant to) {
}
