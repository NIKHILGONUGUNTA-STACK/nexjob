package com.nexjob.common.dto;

import java.time.Instant;
import java.util.Map;

public record HealthResponse(
    String status,
    String service,
    String version,
    Instant timestamp,
    Map<String, Object> details
) {
    public static HealthResponse ok(String service, String version, Map<String, Object> details) {
        return new HealthResponse("UP", service, version, Instant.now(), details);
    }

    public static HealthResponse error(String service, String version, String message) {
        return new HealthResponse("DOWN", service, version, Instant.now(), Map.of("error", message));
    }
}
