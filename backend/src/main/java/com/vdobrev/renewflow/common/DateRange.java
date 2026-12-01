package com.vdobrev.renewflow.common;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.lang.Nullable;

public final class DateRange {

    private DateRange() {
    }

    public static void requireOrdered(@Nullable LocalDate from, @Nullable LocalDate to) {
        requireOrdered(from, to, "to");
    }

    public static void requireOrdered(@Nullable LocalDate from, @Nullable LocalDate to, String field) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Request validation failed",
                    Map.of("violations", List.of(Map.of("field", field, "message", "must not be before the start date"))));
        }
    }

    @Nullable
    public static Instant startOf(@Nullable LocalDate date, Clock clock) {
        return date == null ? null : date.atStartOfDay(clock.getZone()).toInstant();
    }

    @Nullable
    public static Instant endOf(@Nullable LocalDate date, Clock clock) {
        return date == null ? null : date.plusDays(1).atStartOfDay(clock.getZone()).toInstant();
    }
}
