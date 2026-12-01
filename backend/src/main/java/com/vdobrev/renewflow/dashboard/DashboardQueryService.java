package com.vdobrev.renewflow.dashboard;

import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.DateRange;
import com.vdobrev.renewflow.common.ErrorCode;
import com.vdobrev.renewflow.dashboard.DashboardResponse.DailyCount;
import com.vdobrev.renewflow.dashboard.DashboardResponse.OfferCount;
import com.vdobrev.renewflow.dashboard.DashboardResponse.StatusCount;
import com.vdobrev.renewflow.dashboard.DashboardResponse.Totals;
import com.vdobrev.renewflow.renewal.RenewalStatus;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DashboardQueryService {

    private static final int DEFAULT_DAYS = 30;
    private static final int MAX_DAYS = 366;

    private static final String PER_DAY = """
            select (created_at at time zone ?)::date as day,
                   count(*) as created,
                   count(*) filter (where status = 'SIGNED') as signed,
                   count(*) filter (where status = 'CANCELLED') as cancelled
            from renewal_request
            where created_at >= ? and created_at < ?
            group by day
            """;

    private static final String PER_OFFER = """
            select o.name, count(*) as total
            from renewal_request r
            join offer o on o.id = r.offer_id
            where r.created_at >= ? and r.created_at < ?
            group by o.name
            order by total desc, o.name
            """;

    private static final String PER_STATUS = """
            select status, count(*) as total
            from renewal_request
            where created_at >= ? and created_at < ?
            group by status
            """;

    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    DashboardQueryService(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(@Nullable LocalDate requestedFrom, @Nullable LocalDate requestedTo) {
        var to = requestedTo != null ? requestedTo : LocalDate.now(clock);
        var from = requestedFrom != null ? requestedFrom : to.minusDays(DEFAULT_DAYS - 1L);
        DateRange.requireOrdered(from, to);
        if (ChronoUnit.DAYS.between(from, to) >= MAX_DAYS) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "The period must not exceed " + MAX_DAYS + " days");
        }
        var start = Timestamp.from(DateRange.startOf(from, clock));
        var end = Timestamp.from(DateRange.endOf(to, clock));

        var perStatus = perStatus(start, end);
        var signed = countOf(perStatus, RenewalStatus.SIGNED);
        var cancelled = countOf(perStatus, RenewalStatus.CANCELLED);
        var open = countOf(perStatus, RenewalStatus.DRAFT) + countOf(perStatus, RenewalStatus.PENDING_SIGNATURE);
        var created = perStatus.stream().mapToLong(StatusCount::count).sum();
        var totals = new Totals(created, signed, cancelled, open, DashboardMath.conversionPercent(signed, cancelled));

        return new DashboardResponse(from, to, totals, perDay(from, to, start, end), perOffer(start, end), perStatus);
    }

    private List<DailyCount> perDay(LocalDate from, LocalDate to, Timestamp start, Timestamp end) {
        var rows = jdbcTemplate.query(PER_DAY,
                (rs, row) -> new DailyCount(rs.getObject("day", LocalDate.class), rs.getLong("created"),
                        rs.getLong("signed"), rs.getLong("cancelled")),
                clock.getZone().getId(), start, end);
        var byDay = rows.stream().collect(Collectors.toMap(DailyCount::date, Function.identity()));
        return DashboardMath.fillMissingDays(from, to, byDay);
    }

    private List<OfferCount> perOffer(Timestamp start, Timestamp end) {
        return jdbcTemplate.query(PER_OFFER,
                (rs, row) -> new OfferCount(rs.getString("name"), rs.getLong("total")), start, end);
    }

    private List<StatusCount> perStatus(Timestamp start, Timestamp end) {
        var counts = new EnumMap<RenewalStatus, Long>(RenewalStatus.class);
        jdbcTemplate.query(PER_STATUS,
                rs -> {
                    counts.put(RenewalStatus.valueOf(rs.getString("status")), rs.getLong("total"));
                },
                start, end);
        return Arrays.stream(RenewalStatus.values())
                .map(status -> new StatusCount(status, counts.getOrDefault(status, 0L)))
                .toList();
    }

    private static long countOf(List<StatusCount> perStatus, RenewalStatus status) {
        return perStatus.stream().filter(count -> count.status() == status).mapToLong(StatusCount::count).sum();
    }
}
