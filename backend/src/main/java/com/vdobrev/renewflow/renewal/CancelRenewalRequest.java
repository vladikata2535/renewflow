package com.vdobrev.renewflow.renewal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record CancelRenewalRequest(@NotBlank @Size(max = 500) String reason) {
}
