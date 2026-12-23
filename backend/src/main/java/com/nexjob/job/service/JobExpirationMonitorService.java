package com.nexjob.job.service;

import com.nexjob.client.PythonIntelligenceClient;
import com.nexjob.client.PythonIntelligenceClient.PythonVerifyLinkItem;
import com.nexjob.client.PythonIntelligenceClient.PythonVerifyLinkResult;
import com.nexjob.job.entity.Job;
import com.nexjob.job.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class JobExpirationMonitorService {

    private static final Logger log = LoggerFactory.getLogger(JobExpirationMonitorService.class);

    private final JobRepository jobRepository;
    private final PythonIntelligenceClient pythonClient;

    public JobExpirationMonitorService(JobRepository jobRepository, PythonIntelligenceClient pythonClient) {
        this.jobRepository = jobRepository;
        this.pythonClient = pythonClient;
    }

    /**
     * Autonomous background sweep every 30 minutes to verify active India job apply URLs
     * and expire 404/closed postings from the central catalogue.
     */
    @Scheduled(fixedDelay = 1800000, initialDelay = 90000)
    public void scheduledLinkVerification() {
        try {
            Map<String, Object> summary = verifyActiveLinks(80);
            log.info("Autonomous link verifier sweep: checked={}, expired={}",
                    summary.get("checkedCount"), summary.get("expiredCount"));
        } catch (Exception ex) {
            log.warn("Scheduled link verification failed: {}", ex.getMessage());
        }
    }

    @Transactional
    public Map<String, Object> verifyActiveLinks(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        List<Job> candidates = jobRepository.findOldestActiveIndiaJobsForVerification(PageRequest.of(0, safeLimit));
        if (candidates.isEmpty()) {
            return Map.of("checkedCount", 0, "expiredCount", 0, "expiredJobs", List.of());
        }

        Map<String, Job> byId = new HashMap<>();
        List<PythonVerifyLinkItem> items = new ArrayList<>();
        for (Job job : candidates) {
            if (job.getApplyUrl() != null && !job.getApplyUrl().isBlank()) {
                byId.put(job.getId().toString(), job);
                items.add(new PythonVerifyLinkItem(job.getId().toString(), job.getApplyUrl()));
            }
        }

        List<PythonVerifyLinkResult> results = pythonClient.verifyLinksBatch(items);
        Instant now = Instant.now();
        int expiredCount = 0;
        List<Map<String, String>> expiredList = new ArrayList<>();

        for (PythonVerifyLinkResult res : results) {
            Job job = byId.get(res.job_id());
            if (job == null) continue;
            if (!res.is_live()) {
                job.setListingStatus("EXPIRED");
                job.setLastSeenAt(now);
                expiredCount++;
                expiredList.add(Map.of(
                        "id", res.job_id(),
                        "title", job.getTitle(),
                        "company", job.getCompanyName(),
                        "reason", res.reason()
                ));
            } else {
                job.setLastSeenAt(now);
            }
            jobRepository.save(job);
        }

        return Map.of(
                "checkedCount", results.size(),
                "expiredCount", expiredCount,
                "expiredJobs", expiredList
        );
    }
}
