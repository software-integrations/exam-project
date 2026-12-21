package dk.ek.delivery.rest.auth;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

// Login and logout. Keycloak is the OAuth2 authorization server: it checks the password and
// issues the JWT. This controller is a thin proxy, so the API still has its own login endpoint.
@RestController
@RequestMapping(AuthController.PATH)
public class AuthController {

    // The base path of the auth endpoints. "v1" in the URL is the API version.
    public static final String PATH = "/api/v1/auth";

    private final RestClient http;
    private final String tokenUri;
    private final String clientId;
    private final TokenDenylist denylist;

    public AuthController(RestClient.Builder http, @Value("${keycloak.token-uri}") String tokenUri,
                          @Value("${keycloak.client-id}") String clientId, TokenDenylist denylist) {
        this.http = http.build();
        this.tokenUri = tokenUri;
        this.clientId = clientId;
        this.denylist = denylist;
    }

    // POST /api/v1/auth/login -> asks Keycloak for an access token
    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request) {
        // 1. The OAuth2 token request. Keycloak expects form fields here, not JSON.
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password"); // resource owner password credentials
        form.add("client_id", clientId);
        form.add("username", request.username());
        form.add("password", request.password());

        // 2. Keycloak checks the password. A wrong user or password gives 400 ("invalid_grant").
        Map<String, Object> token;
        try {
            token = http.post()
                    .uri(tokenUri)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Keycloak is unavailable");
        } catch (RestClientResponseException e) {
            // Keycloak answers "400 invalid_grant" for a wrong user or password (RFC 6749 §5.2).
            // Our endpoint is a normal REST endpoint, so it answers 401 Unauthorized instead.
            if (e.getStatusCode().is4xxClientError()) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak rejected the token request");
        }
        if (token == null || token.get("access_token") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak returned no access token");
        }

        // 3. Answer in the standard OAuth2 token response format.
        return Map.of(
                "access_token", token.get("access_token"),
                "token_type", token.get("token_type"),
                "expires_in", token.get("expires_in"));
    }

    // POST /api/v1/auth/logout -> revokes the token that was used to call this endpoint
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        denylist.revoke(jwt.getId(), jwt.getExpiresAt());
        return ResponseEntity.noContent().build();
    }
}
