package com.vdobrev.renewflow.audit;

import com.vdobrev.renewflow.auth.UserLoggedInEvent;
import com.vdobrev.renewflow.offer.OfferChangedEvent;
import com.vdobrev.renewflow.renewal.RenewalEvent;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class AuditEventListener {

    private final AuditService auditService;

    AuditEventListener(AuditService auditService) {
        this.auditService = auditService;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    void on(RenewalEvent event) {
        var action = switch (event.type()) {
            case CREATED -> AuditAction.RENEWAL_CREATED;
            case DOCUMENT_GENERATED -> AuditAction.RENEWAL_DOCUMENT_GENERATED;
            case SIGNED -> AuditAction.RENEWAL_SIGNED;
            case CANCELLED -> AuditAction.RENEWAL_CANCELLED;
        };
        auditService.record(event.actor(), action, "RENEWAL", event.renewalId(), event.details());
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    void on(OfferChangedEvent event) {
        var action = switch (event.type()) {
            case CREATED -> AuditAction.OFFER_CREATED;
            case UPDATED -> AuditAction.OFFER_UPDATED;
            case ACTIVATED -> AuditAction.OFFER_ACTIVATED;
            case DEACTIVATED -> AuditAction.OFFER_DEACTIVATED;
        };
        auditService.record(event.actor(), action, "OFFER", event.offerId(), event.details());
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    void on(UserLoggedInEvent event) {
        auditService.record(event.username(), AuditAction.USER_LOGGED_IN, "USER", event.userId(), Map.of());
    }
}
