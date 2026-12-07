package com.nexjob.source.controller;

import com.nexjob.source.dto.*;
import com.nexjob.source.service.JobSourceSyncService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sources")
public class SourceController {

    private final JobSourceSyncService syncService;

    public SourceController(JobSourceSyncService syncService) {
        this.syncService = syncService;
    }

    @GetMapping("/companies")
    public ResponseEntity<List<CompanyDto>> listCompanies(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(syncService.listCompanies(category, priority, q));
    }

    @GetMapping
    public ResponseEntity<List<JobSourceDto>> listSources() {
        return ResponseEntity.ok(syncService.listSources());
    }

    @PostMapping
    public ResponseEntity<JobSourceDto> createSource(@Valid @RequestBody CreateJobSourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(syncService.createSource(request));
    }

    @PostMapping("/{sourceId}/sync")
    public ResponseEntity<SyncResultDto> triggerSync(@PathVariable UUID sourceId) {
        return ResponseEntity.ok(syncService.syncSource(sourceId));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<HarvestedJobListingDto>> listActiveJobs(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(syncService.listActiveHarvestedJobs(q, location));
    }
}
