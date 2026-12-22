package com.shade.morgue.auth;

import com.shade.morgue.ApiTest;
import com.shade.morgue.auth.AuthController.LoginRequest;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.*;

class AuthTests extends ApiTest {
    @Autowired JwtEncoder encoder;

    @ParameterizedTest
    @CsvSource({"testuser,wrong", "unknown,testpassword"})
    void invalidCredentials(String username, String password) {
        restTestClient.post().uri("/auth/login")
                .body(new LoginRequest(username, password))
                .exchange().expectStatus().isUnauthorized();
    }

    @Test
    void requiresToken() {
        restTestClient.get().uri("/deceased").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void rejectsModifiedSignature() {
        String jwt = login();
        int start = jwt.lastIndexOf('.') + 1;
        String modified = jwt.substring(0, start) + (jwt.charAt(start) == 'A' ? "B" : "A")
                + jwt.substring(start + 1);
        restTestClient.get().uri("/deceased").headers(h -> h.setBearerAuth(modified))
                .exchange().expectStatus().isUnauthorized();
    }

    @ParameterizedTest
    @CsvSource({
            "morgue-backend,morgue-api,-300,ROLE_ADMIN,401",
            "other,morgue-api,300,ROLE_ADMIN,401",
            "morgue-backend,other,300,ROLE_ADMIN,401",
            "morgue-backend,morgue-api,300,ROLE_GUEST,403",
            "morgue-backend,morgue-api,300,ROLE_EMPLOYEE,200"
    })
    void validatesClaims(String issuer, String audience, int seconds, String role, int status) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .issuer(issuer).audience(List.of(audience)).subject("employee")
                .issuedAt(now.minusSeconds(600)).expiresAt(now.plusSeconds(seconds))
                .claim("roles", List.of(role)).build();
        var jwt = encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        restTestClient.get().uri("/deceased").headers(h -> h.setBearerAuth(jwt))
                .exchange().expectStatus().isEqualTo(status);
    }
}
