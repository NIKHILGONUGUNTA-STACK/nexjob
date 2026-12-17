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

    public record PythonNormalizeItem(
        String raw_job_record_id,
        String company_slug,
        String company_name,
        String title,
        String location,
        String work_arrangement,
        String employment_type,
        String experience_label,
        String salary_label,
        String skills_csv,
        String description_raw
    ) {}

    public record PythonNormalizedRequirement(
        String requirement_type,
        String requirement_text
    ) {}

    public record PythonNormalizedJob(
        String raw_job_record_id,
        String canonical_key,
        String normalized_title,
        String normalized_city,
        String work_arrangement,
        String employment_type,
        String seniority_level,
        String experience_label,
        String salary_label,
        String description_clean,
        List<String> skills,
        List<PythonNormalizedRequirement> requirements,
        String enrichment_source
    ) {}

    public record PythonNormalizeFailure(
        String raw_job_record_id,
        String error_message
    ) {}

    public record PythonNormalizeBatchRequest(List<PythonNormalizeItem> items) {}

    public record PythonNormalizeBatchResponse(
        List<PythonNormalizedJob> normalized,
        List<PythonNormalizeFailure> failures
    ) {}

    public record PythonOffCampusCheckRequest(
        String job_id,
        String company_name,
        String title,
        String apply_url,
        String current_status,
        String current_window
    ) {}

    public record PythonOffCampusCheckResult(
        String job_id,
        String program_status,
        String tentative_window,
        String agent_reasoning,
        boolean used_gemini,
        List<String> tool_calls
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

    public PythonNormalizeBatchResponse normalizeBatch(List<PythonNormalizeItem> items) {
        String targetUrl = pythonServiceUrl + "/internal/ingestion/normalize";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Secret", internalApiSecret);

        HttpEntity<PythonNormalizeBatchRequest> entity = new HttpEntity<>(
                new PythonNormalizeBatchRequest(items), headers
        );
        ResponseEntity<PythonNormalizeBatchResponse> response = restTemplate.exchange(
                targetUrl,
                HttpMethod.POST,
                entity,
                PythonNormalizeBatchResponse.class
        );
        return response.getBody();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getAiStatus() {
        String targetUrl = pythonServiceUrl + "/internal/ai/status";
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Internal-Secret", internalApiSecret);
            ResponseEntity<Map> response = restTemplate.exchange(
                    targetUrl, HttpMethod.GET, new HttpEntity<>(headers), Map.class
            );
            return response.getBody() != null ? response.getBody() : Map.of("gemini_configured", false);
        } catch (Exception ex) {
            return Map.of("gemini_configured", false, "error", ex.getMessage());
        }
    }

    public PythonOffCampusCheckResult checkOffCampusProgram(PythonOffCampusCheckRequest payload) {
        String targetUrl = pythonServiceUrl + "/internal/ai/check-offcampus";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Secret", internalApiSecret);
        ResponseEntity<PythonOffCampusCheckResult> response = restTemplate.exchange(
                targetUrl, HttpMethod.POST, new HttpEntity<>(payload, headers), PythonOffCampusCheckResult.class
        );
        return response.getBody();
    }

    public record PythonVerifyLinkItem(String job_id, String apply_url) {}
    public record PythonVerifyLinkResult(String job_id, boolean is_live, String reason) {}
    public record PythonVerifyLinksBatchRequest(List<PythonVerifyLinkItem> items) {}
    public record PythonVerifyLinksBatchResponse(List<PythonVerifyLinkResult> results) {}

    public List<PythonVerifyLinkResult> verifyLinksBatch(List<PythonVerifyLinkItem> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        String targetUrl = pythonServiceUrl + "/internal/ai/verify-links-batch";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Secret", internalApiSecret);
        ResponseEntity<PythonVerifyLinksBatchResponse> response = restTemplate.exchange(
                targetUrl, HttpMethod.POST,
                new HttpEntity<>(new PythonVerifyLinksBatchRequest(items), headers),
                PythonVerifyLinksBatchResponse.class
        );
        return response.getBody() != null && response.getBody().results() != null
                ? response.getBody().results()
                : List.of();
    }
}
