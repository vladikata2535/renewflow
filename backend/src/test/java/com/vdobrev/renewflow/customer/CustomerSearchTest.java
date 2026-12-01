package com.vdobrev.renewflow.customer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CustomerSearchTest {

    @Test
    void matchesNamesAndCustomerNumbersCaseInsensitively() {
        var search = CustomerSearch.of("  NT-1002 ");

        assertThat(search.textPattern()).isEqualTo("%nt-1002%");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0888 123 456", "0888-123-456", "0888123456", "(0888) 123456"})
    void convertsNationalMobileFormatToInternational(String query) {
        var search = CustomerSearch.of(query);

        assertThat(search.phonePattern()).isEqualTo("%+359888123456%");
    }

    @Test
    void keepsInternationalNumbersAsTyped() {
        var search = CustomerSearch.of("+359 888 12");

        assertThat(search.phonePattern()).isEqualTo("%+35988812%");
    }
}
