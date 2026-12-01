package com.vdobrev.renewflow.document;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class ContractNumberGenerator {

    private static final long SERIAL_LIMIT = 100_000;

    private final ContractNumberSequence sequence;
    private final Clock clock;

    ContractNumberGenerator(ContractNumberSequence sequence, Clock clock) {
        this.sequence = sequence;
        this.clock = clock;
    }

    public String next() {
        var date = LocalDate.now(clock).format(DateTimeFormatter.BASIC_ISO_DATE);
        return "RF-%s-%05d".formatted(date, sequence.next() % SERIAL_LIMIT);
    }
}
