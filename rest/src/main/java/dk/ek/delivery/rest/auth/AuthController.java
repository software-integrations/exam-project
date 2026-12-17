package dk.ek.delivery.rest.auth;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Login and logout. Keycloak checks the password and issues the JWT. We revoke it ourselves in Redis.
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final KeycloakClient keycloak;
    private final TokenDenylist denylist;

    public AuthController(KeycloakClient keycloak, TokenDenylist denylist) {
        this.keycloak = keycloak;
        this.denylist = denylist;
    }

    // POST /api/v1/auth/login -> gets a JWT access token from Keycloak
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return keycloak.requestToken(request.username(), request.password());
    }

    // POST /api/v1/auth/logout -> revokes the token that was used to call this endpoint
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        denylist.revoke(jwt.getId(), jwt.getExpiresAt());
        return ResponseEntity.noContent().build();
    }
}
