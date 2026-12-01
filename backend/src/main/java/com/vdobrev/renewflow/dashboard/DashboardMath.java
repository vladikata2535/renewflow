package com.vdobrev.renewflow.dashboard;

import com.vdobrev.renewflow.dashboard.DashboardResponse.DailyCount;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

final class DashboardMath {

    private DashboardMath() {
    }

    static BigDecimal conversionPercent(long signed, long cancelled) {
        var decided = signed + cancelled;
        if (decided == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return BigDecimal.valueOf(signed * 100L).divide(BigDecimal.valueOf(decided), 1, RoundingMode.HALF_UP);
    }

    static List<DailyCount> fillMissingDays(LocalDate from, LocalDate to, Map<LocalDate, DailyCount> countsByDay) {
        return from.datesUntil(to.plusDays(1))
                .map(day -> countsByDay.getOrDefault(day, new DailyCount(day, 0, 0, 0)))
                .toList();
    }
}
