package com.vdobrev.renewflow;

import static com.vdobrev.renewflow.SeedData.CUSTOMER_COUNT;
import static com.vdobrev.renewflow.SeedData.ELIGIBLE_CONSUMER;
import static com.vdobrev.renewflow.SeedData.ELIGIBLE_CONSUMER_NUMBER;
import static com.vdobrev.renewflow.SeedData.ELIGIBLE_CONSUMER_PHONE_NATIONAL;
import static com.vdobrev.renewflow.SeedData.EXPIRED_LONG_AGO_CONSUMER;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.oneOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;

class CustomerSearchIT extends IntegrationTest {

    private String token;

    @BeforeEach
    void signIn() throws Exception {
        token = agentToken();
    }

    @Test
    void paginatesAllCustomersSortedByName() throws Exception {
        search("?page=1&size=10")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(CUSTOMER_COUNT))
                .andExpect(jsonPath("$.totalPages").value(4));
    }

    @Test
    void findsCustomerByNationalPhoneNumber() throws Exception {
        search("?query=" + ELIGIBLE_CONSUMER_PHONE_NATIONAL)
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(ELIGIBLE_CONSUMER));
    }

    @Test
    void findsCustomerByCustomerNumberIgnoringCase() throws Exception {
        search("?query=" + ELIGIBLE_CONSUMER_NUMBER.toLowerCase())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].customerNumber").value(ELIGIBLE_CONSUMER_NUMBER));
    }

    @Test
    void findsCustomersByPartOfTheName() throws Exception {
        search("?query=petrov")
                .andExpect(jsonPath("$.content[*].lastName", everyItem(is("Petrov"))))
                .andExpect(jsonPath("$.content[*].firstName", hasItem("Ivan")));
    }

    @Test
    void rejectsPageSizeAboveLimit() throws Exception {
        search("?size=500")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
    }

    @Test
    void returnsCustomerDetailsWithContractsAndRenewals() throws Exception {
        mockMvc.perform(get("/api/v1/customers/{id}", 34).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer.id").value(34))
                .andExpect(jsonPath("$.contracts[*].status", hasItem("REPLACED")))
                .andExpect(jsonPath("$.renewals[0].status").value("SIGNED"));
    }

    @Test
    void listsAvailableOffersForEligibleCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/customers/{id}/eligibility", ELIGIBLE_CONSUMER)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.reasons").isEmpty())
                .andExpect(jsonPath("$.contractInScope.status").value("ACTIVE"))
                .andExpect(jsonPath("$.offers.length()").value(5))
                .andExpect(jsonPath("$.offers[*].segment", everyItem(oneOf("CONSUMER", "ALL"))));
    }

    @Test
    void explainsWhyCustomerIsNotEligible() throws Exception {
        mockMvc.perform(get("/api/v1/customers/{id}/eligibility", EXPIRED_LONG_AGO_CONSUMER)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(false))
                .andExpect(jsonPath("$.reasons[0].code").value("CONTRACT_EXPIRED_TOO_LONG_AGO"))
                .andExpect(jsonPath("$.offers").isEmpty());
    }

    @Test
    void returnsNotFoundForUnknownCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/customers/{id}", 99_999).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    private ResultActions search(String queryString) throws Exception {
        return mockMvc.perform(get("/api/v1/customers" + queryString).header(HttpHeaders.AUTHORIZATION, bearer(token)));
    }
}
