package com.nexjob.auth.security;

import com.nexjob.common.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
public class GoogleTokenVerifierService {

    private static final String GOOGLE_TOKENINFO_URL = "https://oauth2.googleapis.com/tokeninfo";

    private final RestTemplate restTemplate = new RestTemplate();
    private final String expectedClientId;

    public GoogleTokenVerifierService(@Value("${app.google.client-id:}") String expectedClientId) {
        this.expectedClientId = expectedClientId == null ? "" : expectedClientId.trim();
    }

    public record GoogleUserPayload(
        String subjectId,
        String email,
        String firstName,
        String lastName
    ) {}

    @SuppressWarnings("unchecked")
    public GoogleUserPayload verifyIdToken(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            throw new UnauthorizedException("Google ID token is required");
        }

        String url = UriComponentsBuilder.fromHttpUrl(GOOGLE_TOKENINFO_URL)
                .queryParam("id_token", idToken)
                .toUriString();

        Map<String, Object> claims;
        try {
            claims = restTemplate.getForObject(url, Map.class);
        } catch (RestClientException ex) {
            throw new UnauthorizedException("Invalid or expired Google ID token");
        }

        if (claims == null || claims.get("sub") == null || claims.get("email") == null) {
            throw new UnauthorizedException("Incomplete Google token payload");
        }

        if (!"true".equalsIgnoreCase(String.valueOf(claims.get("email_verified")))) {
            throw new UnauthorizedException("Google email is not verified");
        }

        if (!expectedClientId.isBlank()) {
            String audience = String.valueOf(claims.get("aud"));
            if (!expectedClientId.equals(audience)) {
                throw new UnauthorizedException("Google token audience mismatch");
            }
        }

        String email = String.valueOf(claims.get("email")).trim().toLowerCase();
        String givenName = claims.get("given_name") != null ? String.valueOf(claims.get("given_name")).trim() : "NexJob";
        String familyName = claims.get("family_name") != null ? String.valueOf(claims.get("family_name")).trim() : "Candidate";
        String sub = String.valueOf(claims.get("sub"));

        return new GoogleUserPayload(sub, email, givenName, familyName);
    }
}
