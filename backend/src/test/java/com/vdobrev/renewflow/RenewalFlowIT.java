package com.vdobrev.renewflow;

import static com.vdobrev.renewflow.SeedData.CONSUMER_LOYALTY_OFFER;
import static com.vdobrev.renewflow.SeedData.ELIGIBLE_CONSUMER;
import static com.vdobrev.renewflow.SeedData.INACTIVE_OFFER;
import static com.vdobrev.renewflow.SeedData.RECENTLY_EXPIRED_CONSUMER;
import static com.vdobrev.renewflow.SeedData.RENEWAL_IN_PROGRESS_CUSTOMER;
import static com.vdobrev.renewflow.SeedData.SOHO_ONLY_OFFER;
import static com.vdobrev.renewflow.SeedData.UNPAID_BALANCE_CONSUMER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;

class RenewalFlowIT extends IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String token;

    @BeforeEach
    void signIn() throws Exception {
        token = agentToken();
    }

    @Test
    void signsRenewalAndReplacesPreviousContract() throws Exception {
        var created = body(createRenewal(ELIGIBLE_CONSUMER, CONSUMER_LOYALTY_OFFER)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.allowedActions[0]").value("GENERATE_DOCUMENT"))
                .andReturn());
        var renewalId = created.path("id").asLong();
        var previousContractId = created.path("previousContract").path("id").asLong();
        var previousEnd = LocalDate.parse(created.path("previousContract").path("endDate").asText());

        mockMvc.perform(post("/api/v1/renewals/{id}/document", renewalId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_SIGNATURE"))
                .andExpect(jsonPath("$.documentAvailable").value(true))
                .andExpect(jsonPath("$.contractNumber").value(matchesPattern("RF-\\d{8}-\\d{5}")));

        var signed = body(mockMvc.perform(post("/api/v1/renewals/{id}/sign", renewalId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SIGNED"))
                .andExpect(jsonPath("$.allowedActions").isEmpty())
                .andReturn());

        var newContract = signed.path("newContract");
        assertThat(newContract.path("status").asText()).isEqualTo("ACTIVE");
        assertThat(LocalDate.parse(newContract.path("startDate").asText())).isEqualTo(previousEnd.plusDays(1));
        assertThat(LocalDate.parse(newContract.path("endDate").asText()))
                .isEqualTo(previousEnd.plusDays(1).plusMonths(24).minusDays(1));
        assertThat(newContract.path("monthlyPrice").decimalValue()).isEqualByComparingTo("16.99");
        assertThat(contractStatus(previousContractId)).isEqualTo("REPLACED");
        assertThat(auditActionsFor(renewalId)).containsExactly(
                "RENEWAL_CREATED", "RENEWAL_DOCUMENT_GENERATED", "RENEWAL_SIGNED");
    }

    @Test
    void startsNewContractTodayWhenPreviousContractAlreadyExpired() throws Exception {
        var renewalId = body(createRenewal(RECENTLY_EXPIRED_CONSUMER, CONSUMER_LOYALTY_OFFER).andReturn())
                .path("id").asLong();
        generateDocument(renewalId);

        mockMvc.perform(post("/api/v1/renewals/{id}/sign", renewalId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newContract.startDate").value(LocalDate.now().toString()));
    }

    @Test
    void servesGeneratedContractAsPdf() throws Exception {
        var renewalId = body(createRenewal(ELIGIBLE_CONSUMER, CONSUMER_LOYALTY_OFFER).andReturn()).path("id").asLong();
        generateDocument(renewalId);

        var pdf = mockMvc.perform(get("/api/v1/renewals/{id}/document", renewalId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        startsWith("inline; filename=\"RF-")))
                .andReturn().getResponse().getContentAsByteArray();

        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    void rejectsRenewalForCustomerWithUnpaidBalance() throws Exception {
        createRenewal(UNPAID_BALANCE_CONSUMER, CONSUMER_LOYALTY_OFFER)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errorCode").value("NOT_ELIGIBLE"))
                .andExpect(jsonPath("$.reasons[0].code").value("UNPAID_BALANCE"));
    }

    @Test
    void rejectsSecondRenewalWhileOneIsInProgress() throws Exception {
        createRenewal(RENEWAL_IN_PROGRESS_CUSTOMER, SOHO_ONLY_OFFER)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.reasons[0].code").value("RENEWAL_IN_PROGRESS"));
    }

    @Test
    void rejectsOfferOutsideTheCustomerSegment() throws Exception {
        createRenewal(ELIGIBLE_CONSUMER, SOHO_ONLY_OFFER)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("OFFER_NOT_AVAILABLE"));
    }

    @Test
    void rejectsInactiveOffer() throws Exception {
        createRenewal(ELIGIBLE_CONSUMER, INACTIVE_OFFER)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("OFFER_NOT_AVAILABLE"));
    }

    @Test
    void returnsConflictWhenSigningBeforeTheDocumentIsGenerated() throws Exception {
        var renewalId = body(createRenewal(ELIGIBLE_CONSUMER, CONSUMER_LOYALTY_OFFER).andReturn()).path("id").asLong();

        mockMvc.perform(post("/api/v1/renewals/{id}/sign", renewalId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("INVALID_STATE_TRANSITION"))
                .andExpect(jsonPath("$.currentStatus").value("DRAFT"))
                .andExpect(jsonPath("$.targetStatus").value("SIGNED"));
    }

    @Test
    void cancelsRenewalWithReasonAndRejectsFurtherTransitions() throws Exception {
        var renewalId = body(createRenewal(ELIGIBLE_CONSUMER, CONSUMER_LOYALTY_OFFER).andReturn()).path("id").asLong();

        cancel(renewalId, "Customer wants to compare offers")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancelReason").value("Customer wants to compare offers"));

        mockMvc.perform(post("/api/v1/renewals/{id}/document", renewalId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("INVALID_STATE_TRANSITION"));
        mockMvc.perform(post("/api/v1/renewals/{id}/sign", renewalId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isConflict());
    }

    @Test
    void requiresReasonToCancel() throws Exception {
        var renewalId = body(createRenewal(ELIGIBLE_CONSUMER, CONSUMER_LOYALTY_OFFER).andReturn()).path("id").asLong();

        cancel(renewalId, " ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("reason"));
    }

    @Test
    void returnsNotFoundForUnknownRenewal() throws Exception {
        mockMvc.perform(get("/api/v1/renewals/{id}", 99_999).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    private ResultActions createRenewal(long customerId, long offerId) throws Exception {
        return mockMvc.perform(post("/api/v1/renewals")
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("customerId", customerId, "offerId", offerId))));
    }

    private void generateDocument(long renewalId) throws Exception {
        mockMvc.perform(post("/api/v1/renewals/{id}/document", renewalId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());
    }

    private ResultActions cancel(long renewalId, String reason) throws Exception {
        return mockMvc.perform(post("/api/v1/renewals/{id}/cancel", renewalId)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("reason", reason))));
    }

    private String contractStatus(long contractId) {
        return jdbcTemplate.queryForObject("select status from contract where id = ?", String.class, contractId);
    }

    private List<String> auditActionsFor(long renewalId) {
        return jdbcTemplate.queryForList(
                "select action from audit_event where entity_type = 'RENEWAL' and entity_id = ? order by id",
                String.class, String.valueOf(renewalId));
    }
}
