package dk.ek.delivery.rest.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

// The standard OAuth2 token response. We read it from Keycloak and send the same three fields to our client.
// Keycloak also sends a refresh token. We ignore it, so it never leaves the server.
public record TokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("expires_in") long expiresIn) {
}
