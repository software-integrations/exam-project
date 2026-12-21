package dk.ek.delivery.rest.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityConfigTest {
    @Test
    void requiresDeliveryRestAmongAudiences() {
        var validator = SecurityConfig.audienceValidator("delivery-rest");
        var token = Jwt.withTokenValue("test").header("alg", "RS256").subject("dispatcher");
        assertTrue(validator.validate(token.build()).hasErrors());
        assertTrue(validator.validate(token.audience(List.of("other")).build()).hasErrors());
        assertFalse(validator.validate(token.audience(List.of("other", "delivery-rest")).build()).hasErrors());
    }
}
