package com.vdobrev.renewflow.common;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.nio.file.Path;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("renewflow")
public record RenewflowProperties(
        @Valid @NotNull Jwt jwt,
        @Valid @NotNull Eligibility eligibility,
        @Valid @NotNull Documents documents) {

    public record Eligibility(@Positive int renewalWindowDays, @Positive int expiredGraceDays) {
    }

    public record Documents(@NotNull Path storagePath) {
    }

    public record Jwt(
            @NotBlank @Size(min = 32) String secret,
            @NotBlank String issuer,
            @NotNull Duration accessTokenTtl,
            @NotNull Duration refreshTokenTtl) {

        @Override
        public String toString() {
            return "Jwt[issuer=" + issuer + ", accessTokenTtl=" + accessTokenTtl
                    + ", refreshTokenTtl=" + refreshTokenTtl + "]";
        }
    }
}
