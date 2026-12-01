package com.vdobrev.renewflow.offer;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

record OfferRequest(
        @NotNull @Positive Long planId,
        @NotBlank @Size(max = 100) String name,
        @NotNull @ContractDuration Integer durationMonths,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal monthlyPrice,
        @NotNull @Min(0) @Max(100) Integer discountPercent,
        @NotNull OfferSegment segment,
        @NotNull Boolean active,
        @NotNull LocalDate validFrom,
        @NotNull LocalDate validTo) {
}
