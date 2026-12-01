package com.vdobrev.renewflow.renewal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

record CreateRenewalRequest(@NotNull @Positive Long customerId, @NotNull @Positive Long offerId) {
}
