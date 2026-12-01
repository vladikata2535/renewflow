package com.vdobrev.renewflow.auth;

import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import com.vdobrev.renewflow.common.RenewflowProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

@Service
class JwtService {

    static final String ROLE_CLAIM = "role";

    private static final String TOKEN_TYPE = "Bearer";

    private final JwtEncoder encoder;
    private final JwtDecoder refreshTokenDecoder;
    private final RenewflowProperties.Jwt properties;
    private final Clock clock;

    JwtService(JwtEncoder encoder, SecretKey jwtSigningKey, RenewflowProperties properties, Clock clock) {
        this.encoder = encoder;
        this.properties = properties.jwt();
        this.clock = clock;
        this.refreshTokenDecoder = JwtConfig.decoder(jwtSigningKey, TokenType.REFRESH, this.properties.issuer(), clock);
    }

    TokenResponse issueTokens(AppUser user) {
        var now = clock.instant();
        return new TokenResponse(
                encode(user, TokenType.ACCESS, now, properties.accessTokenTtl()),
                encode(user, TokenType.REFRESH, now, properties.refreshTokenTtl()),
                TOKEN_TYPE,
                properties.accessTokenTtl().toSeconds());
    }

    String usernameFromRefreshToken(String refreshToken) {
        try {
            return refreshTokenDecoder.decode(refreshToken).getSubject();
        } catch (JwtException e) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, "The refresh token is invalid or has expired");
        }
    }

    private String encode(AppUser user, TokenType type, Instant issuedAt, Duration ttl) {
        var claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(properties.issuer())
                .subject(user.getUsername())
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(ttl))
                .claim(TokenType.CLAIM, type.claimValue());
        if (type == TokenType.ACCESS) {
            claims.claim(ROLE_CLAIM, user.getRole().name());
        }
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}
