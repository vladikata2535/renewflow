package com.vdobrev.renewflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class AdminIT extends IntegrationTest {

    private String token;

    @BeforeEach
    void signIn() throws Exception {
        token = adminToken();
    }

    @Test
    void createsOfferAndRecordsItInTheAuditLog() throws Exception {
        var offerId = body(mockMvc.perform(post("/api/v1/admin/offers")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(offer("Nova M Winter 12", 12, 10))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.effectiveMonthlyPrice").value(13.49))
                .andReturn()).path("id").asLong();

        mockMvc.perform(get("/api/v1/admin/audit-events?action=OFFER_CREATED")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].entityId").value(String.valueOf(offerId)))
                .andExpect(jsonPath("$.content[0].actor").value("admin"))
                .andExpect(jsonPath("$.content[0].details.name").value("Nova M Winter 12"));
    }

    @Test
    void rejectsOfferWithUnsupportedDurationAndDiscount() throws Exception {
        mockMvc.perform(post("/api/v1/admin/offers")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(offer("Broken offer", 18, 120))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations.length()").value(2));
    }

    @Test
    void deactivatedOfferDisappearsFromEligibleOffers() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/offers/{id}/active", SeedData.CONSUMER_LOYALTY_OFFER)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("active", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        var eligibility = body(mockMvc.perform(get("/api/v1/customers/{id}/eligibility", SeedData.ELIGIBLE_CONSUMER)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andReturn());

        assertThat(eligibility.path("offers").findValuesAsText("id"))
                .doesNotContain(String.valueOf(SeedData.CONSUMER_LOYALTY_OFFER));
    }

    @Test
    void summarisesSeededRenewalsOnTheDashboard() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perDay.length()").value(30))
                .andExpect(jsonPath("$.totals.signed").value(6))
                .andExpect(jsonPath("$.totals.cancelled").value(4))
                .andExpect(jsonPath("$.totals.open").value(3))
                .andExpect(jsonPath("$.totals.conversionPercent").value(60.0));
    }

    private static Map<String, Object> offer(String name, int durationMonths, int discountPercent) {
        var today = LocalDate.now();
        var offer = new HashMap<String, Object>();
        offer.put("planId", 2);
        offer.put("name", name);
        offer.put("durationMonths", durationMonths);
        offer.put("monthlyPrice", 14.99);
        offer.put("discountPercent", discountPercent);
        offer.put("segment", "ALL");
        offer.put("active", true);
        offer.put("validFrom", today.toString());
        offer.put("validTo", today.plusMonths(3).toString());
        return offer;
    }
}
