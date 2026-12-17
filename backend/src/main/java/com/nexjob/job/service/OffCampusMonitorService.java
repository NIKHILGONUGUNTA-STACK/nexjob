package com.nexjob.job.service;

import com.nexjob.client.PythonIntelligenceClient;
import com.nexjob.client.PythonIntelligenceClient.PythonOffCampusCheckRequest;
import com.nexjob.client.PythonIntelligenceClient.PythonOffCampusCheckResult;
import com.nexjob.job.entity.Job;
import com.nexjob.job.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class OffCampusMonitorService {

    private static final Logger log = LoggerFactory.getLogger(OffCampusMonitorService.class);

    private final JobRepository jobRepository;
    private final PythonIntelligenceClient pythonClient;

    public OffCampusMonitorService(JobRepository jobRepository, PythonIntelligenceClient pythonClient) {
        this.jobRepository = jobRepository;
        this.pythonClient = pythonClient;
    }

    /**
     * Runs every 60 minutes to verify Off-Campus & Hackathon portals via the Gemini tool-calling agent
     * (with live web search fallback).
     */
    @Scheduled(fixedDelay = 3600000, initialDelay = 60000)
    public void scheduledOffCampusCheck() {
        Map<String, Object> aiStatus = pythonClient.getAiStatus();
        if (!Boolean.TRUE.equals(aiStatus.get("gemini_configured"))) {
            return;
        }
        refreshOffCampusPrograms(15);
    }

    public List<PythonOffCampusCheckResult> refreshOffCampusPrograms(int limit) {
        List<Job> programs = jobRepository.findByHiringTrackInAndListingStatus(
                List.of("OFF_CAMPUS", "HACKATHON"), "ACTIVE"
        );
        int cap = Math.min(Math.max(1, limit), programs.size());
        List<PythonOffCampusCheckResult> results = new java.util.ArrayList<>();

        for (int i = 0; i < cap; i++) {
            Job job = programs.get(i);
            try {
                PythonOffCampusCheckResult res = pythonClient.checkOffCampusProgram(
                        new PythonOffCampusCheckRequest(
                                job.getId().toString(),
                                job.getCompanyName(),
                                job.getTitle(),
                                job.getApplyUrl(),
                                job.getProgramStatus(),
                                job.getTentativeWindow()
                        )
                );
                if (res != null) {
                    job.setProgramStatus(res.program_status());
                    job.setTentativeWindow(res.tentative_window());
                    job.setLastSeenAt(Instant.now());
                    jobRepository.save(job);
                    results.add(res);
                }
            } catch (Exception ex) {
                log.warn("Off-campus agent check failed for {}: {}", job.getTitle(), ex.getMessage());
            }
        }
        return results;
    }
}
