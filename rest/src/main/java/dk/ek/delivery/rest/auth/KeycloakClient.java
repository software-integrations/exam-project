package dk.ek.delivery.rest.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

// Talks to Keycloak, our OAuth2 authorization server. Keycloak knows the users and issues the tokens.
@Component
public class KeycloakClient {

    private final RestClient http;
    private final String clientId;
    private final String clientSecret;

    public KeycloakClient(RestClient.Builder builder,
                          @Value("${keycloak.url}") String keycloakUrl,
                          @Value("${keycloak.client-id}") String clientId,
                          @Value("${keycloak.client-secret}") String clientSecret) {
        this.http = builder.baseUrl(keycloakUrl + "/realms/delivery/protocol/openid-connect").build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    // Exchanges a username and password for a token (the OAuth2 "password" grant).
    public TokenResponse requestToken(String username, String password) {
        // OAuth2 token requests are sent as form fields, not as JSON.
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("username", username);
        form.add("password", password);

        try {
            return http.post()
                    .uri("/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(TokenResponse.class);
        } catch (HttpClientErrorException.BadRequest e) {
            // Keycloak answers 400 "invalid_grant" for both "no user" and "wrong password".
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Keycloak is not running yet");
        }
    }
}
