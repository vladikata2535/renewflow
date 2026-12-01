package com.vdobrev.renewflow.dashboard;

import static org.assertj.core.api.Assertions.assertThat;

import com.vdobrev.renewflow.dashboard.DashboardResponse.DailyCount;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DashboardMathTest {

    @Test
    void calculatesConversionAsSignedShareOfDecidedRenewals() {
        assertThat(DashboardMath.conversionPercent(6, 4)).isEqualByComparingTo(new BigDecimal("60.0"));
        assertThat(DashboardMath.conversionPercent(2, 1)).isEqualByComparingTo(new BigDecimal("66.7"));
    }

    @Test
    void reportsZeroConversionWhenNothingWasDecided() {
        assertThat(DashboardMath.conversionPercent(0, 0)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void fillsDaysWithoutRenewalsWithZeroes() {
        var from = LocalDate.of(2026, 6, 1);
        var counted = new DailyCount(LocalDate.of(2026, 6, 2), 3, 1, 1);

        var series = DashboardMath.fillMissingDays(from, LocalDate.of(2026, 6, 3), Map.of(counted.date(), counted));

        assertThat(series).containsExactly(
                new DailyCount(from, 0, 0, 0),
                counted,
                new DailyCount(LocalDate.of(2026, 6, 3), 0, 0, 0));
    }
}
