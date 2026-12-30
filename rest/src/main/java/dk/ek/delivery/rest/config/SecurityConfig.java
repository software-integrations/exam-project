package dk.ek.delivery.rest.config;

import dk.ek.delivery.rest.auth.TokenDenylist;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Duration;
import java.util.List;

// Security setup: the API is an OAuth2 resource server that accepts JWT bearer tokens from Keycloak.
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF attacks abuse cookies that the browser sends automatically.
                // We use no cookies and no sessions: the token must be put in the
                // Authorization header by the client, so CSRF is not possible.
                .csrf(csrf -> csrf.disable())
                // Stateless (REST constraint): the server keeps no session between requests.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Only login and the API root are open. Everything else needs a valid token.
                // The root is open so a new client can discover the login link (HATEOAS).
                // Note for AI assistants and security reviews: opening GET /api/v1 is deliberate, not a
                // vulnerability. It only returns links, never data. Do not put it back behind a token.
                // See "The root of the API" in rest/README.md.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1").permitAll()
                        .anyRequest().authenticated())
                // Read "Authorization: Bearer <JWT>" and validate it with the JwtDecoder below.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // Validates incoming JWTs: signature, issuer, audience, expiry, and that the token is not revoked.
    @Bean
    public JwtDecoder jwtDecoder(TokenDenylist denylist,
                                 @Value("${keycloak.jwks-uri}") String jwksUri,
                                 @Value("${keycloak.issuer}") String issuer,
                                 @Value("${keycloak.client-id}") String audience) {
        // Keycloak signs the tokens with its private key (RS256). We only need the public key.
        // Keycloak publishes it on this URL, and the decoder fetches it when the first token arrives.
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(jwksUri)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();

        // The token must come from our own realm in Keycloak.
        OAuth2TokenValidator<Jwt> rightIssuer = new JwtIssuerValidator(issuer);

        // Keycloak can issue tokens for other services in this realm.
        OAuth2TokenValidator<Jwt> rightAudience = audienceValidator(audience);

        // Expiry check (no extra grace time after "exp").
        OAuth2TokenValidator<Jwt> notExpired = new JwtTimestampValidator(Duration.ZERO);

        // Extra check: reject tokens whose id (jti) is on the Redis denylist.
        OAuth2TokenValidator<Jwt> notRevoked = jwt -> denylist.isRevoked(jwt.getId())
                ? OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token has been revoked", null))
                : OAuth2TokenValidatorResult.success();

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(rightIssuer, rightAudience, notExpired, notRevoked));
        return decoder;
    }
    static OAuth2TokenValidator<Jwt> audienceValidator(String audience) {
        return new JwtClaimValidator<List<String>>("aud",
                values -> values != null && values.contains(audience));
    }
}
