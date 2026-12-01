package com.vdobrev.renewflow.auth;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import com.vdobrev.renewflow.common.RenewflowProperties;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-15T10:00:00Z");
    private static final SecretKey KEY =
            new SecretKeySpec("unit-test-jwt-secret-0123456789abcdef".getBytes(UTF_8), "HmacSHA256");
    private static final RenewflowProperties PROPERTIES = new RenewflowProperties(
            new RenewflowProperties.Jwt("unit-test-jwt-secret-0123456789abcdef", "renewflow",
                    Duration.ofMinutes(15), Duration.ofDays(7)),
            new RenewflowProperties.Eligibility(60, 90),
            new RenewflowProperties.Documents(Path.of("build-documents")));

    private final AppUser agent = agent();

    @Test
    void issuesAccessTokenAcceptedByTheAccessDecoderWithRoleClaim() {
        var tokens = serviceAt(NOW).issueTokens(agent);

        var jwt = JwtConfig.decoder(KEY, TokenType.ACCESS, "renewflow", clockAt(NOW)).decode(tokens.accessToken());

        assertThat(jwt.getSubject()).isEqualTo("agent");
        assertThat(jwt.getClaimAsString(JwtService.ROLE_CLAIM)).isEqualTo("AGENT");
        assertThat(jwt.getExpiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(15)));
        assertThat(tokens.tokenType()).isEqualTo("Bearer");
        assertThat(tokens.expiresIn()).isEqualTo(900);
    }

    @Test
    void readsUsernameFromValidRefreshToken() {
        var service = serviceAt(NOW);
        var tokens = service.issueTokens(agent);

        var username = service.usernameFromRefreshToken(tokens.refreshToken());

        assertThat(username).isEqualTo("agent");
    }

    @Test
    void rejectsRefreshTokenUsedAsAccessToken() {
        var tokens = serviceAt(NOW).issueTokens(agent);
        var accessDecoder = JwtConfig.decoder(KEY, TokenType.ACCESS, "renewflow", clockAt(NOW));

        assertThatThrownBy(() -> accessDecoder.decode(tokens.refreshToken())).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsAccessTokenUsedAsRefreshToken() {
        var service = serviceAt(NOW);
        var tokens = service.issueTokens(agent);

        assertThatThrownBy(() -> service.usernameFromRefreshToken(tokens.accessToken()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.INVALID_TOKEN));
    }

    @Test
    void rejectsExpiredRefreshToken() {
        var tokens = serviceAt(NOW).issueTokens(agent);
        var eightDaysLater = serviceAt(NOW.plus(Duration.ofDays(8)));

        assertThatThrownBy(() -> eightDaysLater.usernameFromRefreshToken(tokens.refreshToken()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void rejectsTamperedToken() {
        var service = serviceAt(NOW);
        var refreshToken = service.issueTokens(agent).refreshToken();
        var tampered = refreshToken.substring(0, refreshToken.length() - 2) + "xx";

        assertThatThrownBy(() -> service.usernameFromRefreshToken(tampered)).isInstanceOf(BusinessException.class);
    }

    private static JwtService serviceAt(Instant instant) {
        return new JwtService(new NimbusJwtEncoder(new ImmutableSecret<>(KEY)), KEY, PROPERTIES, clockAt(instant));
    }

    private static Clock clockAt(Instant instant) {
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    private static AppUser agent() {
        var user = mock(AppUser.class);
        when(user.getUsername()).thenReturn("agent");
        when(user.getRole()).thenReturn(Role.AGENT);
        return user;
    }
}
