package com.vdobrev.renewflow.document;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
class DatabaseContractNumberSequence implements ContractNumberSequence {

    private final JdbcTemplate jdbcTemplate;

    DatabaseContractNumberSequence(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long next() {
        return jdbcTemplate.queryForObject("select nextval('contract_number_seq')", Long.class);
    }
}
