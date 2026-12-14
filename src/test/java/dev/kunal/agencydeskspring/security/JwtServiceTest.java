package dev.kunal.agencydeskspring.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "agencydesk-test-signing-key-that-is-at-least-32-bytes";

    private final JwtService jwtService = new JwtService(SECRET);

    @Test
    void tokenContainsOnlyUserIdentityAndStandardTimestamps() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.createToken(userId);

        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(jwtService.readUserId(token)).isEqualTo(userId);
        assertThat(claims.keySet()).containsExactlyInAnyOrderElementsOf(Set.of("sub", "iat", "exp"));
    }
}