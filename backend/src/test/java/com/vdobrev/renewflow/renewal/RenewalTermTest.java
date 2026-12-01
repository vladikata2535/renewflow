package com.vdobrev.renewflow.renewal;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RenewalTermTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Test
    void startsTheDayAfterAnActiveContractEnds() {
        var term = RenewalTerm.following(LocalDate.of(2026, 7, 31), 24, TODAY);

        assertThat(term.startDate()).isEqualTo(LocalDate.of(2026, 8, 1));
        assertThat(term.endDate()).isEqualTo(LocalDate.of(2028, 7, 31));
    }

    @Test
    void startsTodayWhenThePreviousContractHasAlreadyExpired() {
        var term = RenewalTerm.following(LocalDate.of(2026, 5, 1), 12, TODAY);

        assertThat(term.startDate()).isEqualTo(TODAY);
        assertThat(term.endDate()).isEqualTo(LocalDate.of(2027, 6, 14));
    }

    @Test
    void startsTomorrowWhenThePreviousContractEndsToday() {
        var term = RenewalTerm.following(TODAY, 12, TODAY);

        assertThat(term.startDate()).isEqualTo(TODAY.plusDays(1));
    }
}
