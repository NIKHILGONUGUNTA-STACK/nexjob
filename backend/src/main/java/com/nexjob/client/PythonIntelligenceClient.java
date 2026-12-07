package com.nexjob.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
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

    public record PythonHarvestedJob(
        String external_job_id,
        String external_url,
        String title,
        String location,
        String work_arrangement,
        String employment_type,
        String experience_label,
        String salary_label,
        List<String> skills,
        String description_raw,
        String raw_payload_json,
        String content_hash
    ) {}

    public record PythonSyncResponse(
        String job_source_id,
        String status,
        int jobs_fetched,
        List<PythonHarvestedJob> jobs
    ) {}

    public record PythonSyncRequest(
        String job_source_id,
        String source_type,
        String ats_company_slug,
        String api_endpoint,
        String board_url
    ) {}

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

    public PythonSyncResponse syncSource(PythonSyncRequest payload) {
        String targetUrl = pythonServiceUrl + "/internal/ingestion/sync";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Secret", internalApiSecret);

        HttpEntity<PythonSyncRequest> entity = new HttpEntity<>(payload, headers);
        ResponseEntity<PythonSyncResponse> response = restTemplate.exchange(
                targetUrl,
                HttpMethod.POST,
                entity,
                PythonSyncResponse.class
        );
        return response.getBody();
    }
}
