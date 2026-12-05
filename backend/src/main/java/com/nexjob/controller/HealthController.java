package com.nexjob.controller;

import com.nexjob.client.PythonIntelligenceClient;
import com.nexjob.common.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final PythonIntelligenceClient pythonClient;
    private final String environment;

    public HealthController(
            PythonIntelligenceClient pythonClient,
            @Value("${app.environment:development}") String environment) {
        this.pythonClient = pythonClient;
        this.environment = environment;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> getHealth() {
        Map<String, Object> details = new HashMap<>();
        details.put("environment", environment);
        details.put("system", "NexJob Modular Monolith (System B Core)");
        details.put("javaVersion", System.getProperty("java.version"));

        return ResponseEntity.ok(HealthResponse.ok("nexjob-backend", "0.1.0", details));
    }

    @GetMapping("/interservice")
    public ResponseEntity<HealthResponse> getInterserviceHealth() {
        Map<String, Object> pythonHealth = pythonClient.checkInternalHealth();

        Map<String, Object> details = new HashMap<>();
        details.put("springBoot", "UP");
        details.put("pythonIntelligence", pythonHealth);

        boolean isHealthy = "UP".equals(pythonHealth.get("status"));
        if (isHealthy) {
            return ResponseEntity.ok(HealthResponse.ok("nexjob-backend", "0.1.0", details));
        } else {
            return ResponseEntity.status(503).body(
                new HealthResponse("DEGRADED", "nexjob-backend", "0.1.0", java.time.Instant.now(), details)
            );
        }
    }
}
