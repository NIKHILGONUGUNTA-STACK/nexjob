package com.nexjob.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class PythonIntelligenceClient {

    private static final Logger log = LoggerFactory.getLogger(PythonIntelligenceClient.class);

    private final RestTemplate restTemplate;
    private final String pythonServiceUrl;
    private final String internalApiSecret;

    public PythonIntelligenceClient(
            @Value("${python.service.url:http://localhost:8000}") String pythonServiceUrl,
            @Value("${internal.api.secret:nexjob-internal-service-shared-secret-key-2026}") String internalApiSecret) {
        this.restTemplate = new RestTemplate();
        this.pythonServiceUrl = pythonServiceUrl;
        this.internalApiSecret = internalApiSecret;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> checkInternalHealth() {
        String targetUrl = pythonServiceUrl + "/internal/health";
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Internal-Secret", internalApiSecret);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    targetUrl,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            return response.getBody() != null ? response.getBody() : Map.of("status", "EMPTY_RESPONSE");
        } catch (Exception ex) {
            log.warn("Failed to reach Python Intelligence Service at {}: {}", targetUrl, ex.getMessage());
            return Map.of("status", "UNREACHABLE", "error", ex.getMessage());
        }
    }
}
