package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.auth.AppUser;
import com.vdobrev.renewflow.contract.Contract;
import com.vdobrev.renewflow.customer.Customer;
import com.vdobrev.renewflow.offer.Offer;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

@Entity
@Table(name = "renewal_request")
public class RenewalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Contract previousContract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Offer offer;

    @Enumerated(EnumType.STRING)
    private RenewalStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser createdBy;

    private Instant createdAt;

    private String contractNumber;

    private String documentPath;

    private Instant documentGeneratedAt;

    private Instant signedAt;

    private Instant cancelledAt;

    private String cancelReason;

    @ManyToOne(fetch = FetchType.LAZY)
    private Contract newContract;

    @Version
    private long version;

    protected RenewalRequest() {
    }

    static RenewalRequest draft(
            Customer customer, Contract previousContract, Offer offer, AppUser createdBy, Instant createdAt) {
        var renewal = new RenewalRequest();
        renewal.customer = customer;
        renewal.previousContract = previousContract;
        renewal.offer = offer;
        renewal.createdBy = createdBy;
        renewal.createdAt = createdAt;
        renewal.status = RenewalStatus.DRAFT;
        return renewal;
    }

    void markDocumentGenerated(String contractNumber, String documentPath, Instant at) {
        this.status = RenewalStatus.PENDING_SIGNATURE;
        this.contractNumber = contractNumber;
        this.documentPath = documentPath;
        this.documentGeneratedAt = at;
    }

    void markSigned(Contract signedContract, Instant at) {
        this.status = RenewalStatus.SIGNED;
        this.newContract = signedContract;
        this.signedAt = at;
    }

    void cancel(String reason, Instant at) {
        this.status = RenewalStatus.CANCELLED;
        this.cancelReason = reason;
        this.cancelledAt = at;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Contract getPreviousContract() {
        return previousContract;
    }

    public Offer getOffer() {
        return offer;
    }

    public RenewalStatus getStatus() {
        return status;
    }

    public AppUser getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public String getDocumentPath() {
        return documentPath;
    }

    public Instant getDocumentGeneratedAt() {
        return documentGeneratedAt;
    }

    public Instant getSignedAt() {
        return signedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public Contract getNewContract() {
        return newContract;
    }
}
