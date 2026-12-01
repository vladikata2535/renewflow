package com.vdobrev.renewflow.offer;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "offer")
public class Offer {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Plan plan;

    private String name;

    private int durationMonths;

    private BigDecimal monthlyPrice;

    private int discountPercent;

    private boolean active;

    @Enumerated(EnumType.STRING)
    private OfferSegment segment;

    private LocalDate validFrom;

    private LocalDate validTo;

    protected Offer() {
    }

    Offer(Plan plan, OfferRequest request) {
        apply(plan, request);
    }

    void apply(Plan plan, OfferRequest request) {
        this.plan = plan;
        this.name = request.name().strip();
        this.durationMonths = request.durationMonths();
        this.monthlyPrice = request.monthlyPrice();
        this.discountPercent = request.discountPercent();
        this.segment = request.segment();
        this.active = request.active();
        this.validFrom = request.validFrom();
        this.validTo = request.validTo();
    }

    void changeActive(boolean active) {
        this.active = active;
    }

    public BigDecimal getEffectiveMonthlyPrice() {
        var remaining = HUNDRED.subtract(BigDecimal.valueOf(discountPercent));
        return monthlyPrice.multiply(remaining).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Plan getPlan() {
        return plan;
    }

    public String getName() {
        return name;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public boolean isActive() {
        return active;
    }

    public OfferSegment getSegment() {
        return segment;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }
}
