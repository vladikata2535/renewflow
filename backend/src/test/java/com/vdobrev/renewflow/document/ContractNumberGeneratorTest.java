package com.vdobrev.renewflow.document;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class ContractNumberGeneratorTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T09:00:00Z"), ZoneOffset.UTC);

    @Test
    void combinesTodayWithZeroPaddedSequenceValue() {
        var generator = new ContractNumberGenerator(() -> 42, CLOCK);

        assertThat(generator.next()).isEqualTo("RF-20260615-00042");
    }

    @Test
    void producesConsecutiveNumbersFromTheSequence() {
        var sequence = new AtomicLong(7);
        var generator = new ContractNumberGenerator(sequence::incrementAndGet, CLOCK);

        assertThat(generator.next()).isEqualTo("RF-20260615-00008");
        assertThat(generator.next()).isEqualTo("RF-20260615-00009");
    }

    @Test
    void keepsTheSerialToFiveDigits() {
        var generator = new ContractNumberGenerator(() -> 1_234_567, CLOCK);

        assertThat(generator.next()).isEqualTo("RF-20260615-34567").matches("RF-\\d{8}-\\d{5}");
    }
}
