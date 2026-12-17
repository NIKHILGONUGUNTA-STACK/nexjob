package com.nexjob.job.controller;

import com.nexjob.client.PythonIntelligenceClient;
import com.nexjob.job.dto.CanonicalJobDto;
import com.nexjob.job.dto.JobFacetsDto;
import com.nexjob.job.dto.PagedJobsDto;
import com.nexjob.job.service.JobExpirationMonitorService;
import com.nexjob.job.service.JobNormalizationService;
import com.nexjob.job.service.OffCampusMonitorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobCatalogueController {

    private final JobNormalizationService normalizationService;
    private final OffCampusMonitorService offCampusMonitorService;
    private final JobExpirationMonitorService expirationMonitorService;
    private final PythonIntelligenceClient pythonClient;

    public JobCatalogueController(
            JobNormalizationService normalizationService,
            OffCampusMonitorService offCampusMonitorService,
            JobExpirationMonitorService expirationMonitorService,
            PythonIntelligenceClient pythonClient) {
        this.normalizationService = normalizationService;
        this.offCampusMonitorService = offCampusMonitorService;
        this.expirationMonitorService = expirationMonitorService;
        this.pythonClient = pythonClient;
    }

    @GetMapping
    public ResponseEntity<PagedJobsDto> searchJobs(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String employmentType,
            @RequestParam(required = false) String workArrangement,
            @RequestParam(required = false) String hiringTrack,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "newest") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {
        return ResponseEntity.ok(normalizationService.searchActiveJobs(
                q, employmentType, workArrangement, hiringTrack, company, location, sortBy, page, size
        ));
    }

    @GetMapping("/facets")
    public ResponseEntity<JobFacetsDto> getFacets() {
        return ResponseEntity.ok(normalizationService.getFacets());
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

    @GetMapping("/ai-status")
    public ResponseEntity<Map<String, Object>> getAiStatus() {
        return ResponseEntity.ok(pythonClient.getAiStatus());
    }

    @PostMapping("/offcampus/refresh")
    public ResponseEntity<Map<String, Object>> refreshOffCampus(
            @RequestParam(defaultValue = "5") int limit) {
        var results = offCampusMonitorService.refreshOffCampusPrograms(limit);
        return ResponseEntity.ok(Map.of("checkedCount", results.size(), "results", results));
    }

    @PostMapping("/verify-links")
    public ResponseEntity<Map<String, Object>> verifyActiveJobLinks(
            @RequestParam(defaultValue = "35") int limit) {
        return ResponseEntity.ok(expirationMonitorService.verifyActiveLinks(limit));
    }
}
