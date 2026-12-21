package dk.ek.delivery.rest.config;

import dk.ek.delivery.rest.auth.TokenDenylist;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Duration;

// Security setup: the API is an OAuth2 resource server. Keycloak (the authorization server)
// issues the JWTs and signs them with its private key; the API only validates them.
@Configuration
public class SecurityConfig {

    // Who issued the tokens, and where Keycloak publishes the public keys we verify with.
    private final String issuer;
    private final String jwksUri;

    public SecurityConfig(@Value("${keycloak.issuer}") String issuer,
                          @Value("${keycloak.jwks-uri}") String jwksUri) {
        this.issuer = issuer;
        this.jwksUri = jwksUri;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF attacks abuse cookies that the browser sends automatically.
                // We use no cookies and no sessions: the token must be put in the
                // Authorization header by the client, so CSRF is not possible.
                .csrf(csrf -> csrf.disable())
                // Stateless (REST constraint): the server keeps no session between requests.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Only login is open. Everything else needs a valid token.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/login").permitAll()
                        .anyRequest().authenticated())
                // Read "Authorization: Bearer <JWT>" and validate it with the JwtDecoder below.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // Validates incoming JWTs: Keycloak's signature, the issuer, the expiry, and not revoked.
    @Bean
    public JwtDecoder jwtDecoder(TokenDenylist denylist) {
        // The public keys come from Keycloak's JWKS endpoint. RS256: only Keycloak can sign.
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwksUri).build();

        // Extra check: reject tokens whose id (jti) is on the Redis denylist.
        OAuth2TokenValidator<Jwt> notRevoked = jwt -> denylist.isRevoked(jwt.getId())
                ? OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token has been revoked", null))
                : OAuth2TokenValidatorResult.success();

        // Expiry check (no extra grace time after "exp"), issuer check, and our revocation check.
        OAuth2TokenValidator<Jwt> notExpired = new JwtTimestampValidator(Duration.ZERO);
        OAuth2TokenValidator<Jwt> fromOurKeycloak = new JwtIssuerValidator(issuer);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(notExpired, fromOurKeycloak, notRevoked));
        return decoder;
    }
}
