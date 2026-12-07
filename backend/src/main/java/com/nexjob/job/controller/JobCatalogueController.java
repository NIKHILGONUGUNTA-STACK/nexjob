package com.nexjob.job.controller;

import com.nexjob.job.dto.CanonicalJobDto;
import com.nexjob.job.service.JobNormalizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobCatalogueController {

    private final JobNormalizationService normalizationService;

    public JobCatalogueController(JobNormalizationService normalizationService) {
        this.normalizationService = normalizationService;
    }

    @GetMapping
    public ResponseEntity<List<CanonicalJobDto>> listCanonicalJobs(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(normalizationService.listCanonicalJobs(q, location));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(normalizationService.getIngestionStats());
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<CanonicalJobDto> getJob(@PathVariable UUID jobId) {
        return ResponseEntity.ok(normalizationService.getJobById(jobId));
    }

    @PostMapping("/normalize")
    public ResponseEntity<Map<String, Object>> triggerNormalize() {
        int count = normalizationService.normalizePendingBatch();
        return ResponseEntity.ok(Map.of("normalizedCount", count));
    }
}
