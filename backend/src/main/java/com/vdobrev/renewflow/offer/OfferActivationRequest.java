package com.vdobrev.renewflow.offer;

import jakarta.validation.constraints.NotNull;

record OfferActivationRequest(@NotNull Boolean active) {
}
