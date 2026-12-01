package com.vdobrev.renewflow.audit;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.vdobrev.renewflow.auth.UserLoggedInEvent;
import com.vdobrev.renewflow.offer.OfferChangedEvent;
import com.vdobrev.renewflow.renewal.RenewalEvent;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AuditEventListenerTest {

    private final AuditService auditService = mock(AuditService.class);
    private final AuditEventListener listener = new AuditEventListener(auditService);

    @ParameterizedTest
    @CsvSource({
            "CREATED, RENEWAL_CREATED",
            "DOCUMENT_GENERATED, RENEWAL_DOCUMENT_GENERATED",
            "SIGNED, RENEWAL_SIGNED",
            "CANCELLED, RENEWAL_CANCELLED"
    })
    void recordsEveryRenewalTransition(RenewalEvent.Type type, AuditAction expectedAction) {
        var details = Map.<String, Object>of("customerNumber", "NT-100201");

        listener.on(new RenewalEvent(type, 42L, "agent", details));

        verify(auditService).record("agent", expectedAction, "RENEWAL", 42L, details);
    }

    @ParameterizedTest
    @CsvSource({
            "CREATED, OFFER_CREATED",
            "UPDATED, OFFER_UPDATED",
            "ACTIVATED, OFFER_ACTIVATED",
            "DEACTIVATED, OFFER_DEACTIVATED"
    })
    void recordsEveryOfferChange(OfferChangedEvent.Type type, AuditAction expectedAction) {
        var details = Map.<String, Object>of("name", "Nova M Loyalty 24");

        listener.on(new OfferChangedEvent(type, 7L, "admin", details));

        verify(auditService).record("admin", expectedAction, "OFFER", 7L, details);
    }

    @Test
    void recordsSuccessfulLogin() {
        listener.on(new UserLoggedInEvent(1L, "agent"));

        verify(auditService).record("agent", AuditAction.USER_LOGGED_IN, "USER", 1L, Map.of());
    }
}
