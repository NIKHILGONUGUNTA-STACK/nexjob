package com.nexjob.job.service;

import com.nexjob.client.PythonIntelligenceClient;
import com.nexjob.client.PythonIntelligenceClient.*;
import com.nexjob.common.exception.ResourceNotFoundException;
import com.nexjob.job.dto.CanonicalJobDto;
import com.nexjob.job.entity.*;
import com.nexjob.job.repository.*;
import com.nexjob.source.entity.Company;
import com.nexjob.source.entity.JobSource;
import com.nexjob.source.entity.RawJobRecord;
import com.nexjob.source.repository.RawJobRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class JobNormalizationService {

    private static final Logger log = LoggerFactory.getLogger(JobNormalizationService.class);

    private final RawJobRecordRepository rawJobRecordRepository;
    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final JobRequirementRepository jobRequirementRepository;
    private final JobSourceMappingRepository mappingRepository;
    private final DeadLetterRecordRepository dlqRepository;
    private final PythonIntelligenceClient pythonClient;

    public JobNormalizationService(
            RawJobRecordRepository rawJobRecordRepository,
            JobRepository jobRepository,
            JobSkillRepository jobSkillRepository,
            JobRequirementRepository jobRequirementRepository,
            JobSourceMappingRepository mappingRepository,
            DeadLetterRecordRepository dlqRepository,
            PythonIntelligenceClient pythonClient) {
        this.rawJobRecordRepository = rawJobRecordRepository;
        this.jobRepository = jobRepository;
        this.jobSkillRepository = jobSkillRepository;
        this.jobRequirementRepository = jobRequirementRepository;
        this.mappingRepository = mappingRepository;
        this.dlqRepository = dlqRepository;
        this.pythonClient = pythonClient;
    }

    /**
     * Background normalization & deduplication sweep running every 60 seconds
     * (starts 12 seconds after boot so existing HARVESTED raw records normalize immediately).
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 12000)
    public void scheduledNormalizeSweep() {
        try {
            int processed = normalizePendingBatch();
            if (processed > 0) {
                log.info("Phase 4 sweep normalized {} raw job records into canonical catalogue.", processed);
            }
        } catch (Exception ex) {
            log.warn("Scheduled normalization sweep encountered an error: {}", ex.getMessage());
        }
    }

    @Transactional
    public int normalizePendingBatch() {
        List<RawJobRecord> pending = rawJobRecordRepository
                .findTop100ByProcessingStatusInAndActiveAtSourceTrueOrderByLastSeenAtDesc(
                        List.of("HARVESTED", "UPDATED")
                );
        if (pending.isEmpty()) {
            return 0;
        }

        Map<String, RawJobRecord> byId = new HashMap<>();
        List<PythonNormalizeItem> payloadItems = new ArrayList<>();

        for (RawJobRecord raw : pending) {
            byId.put(raw.getId().toString(), raw);
            JobSource src = raw.getJobSource();
            Company co = src != null ? src.getCompany() : null;
            String companyName = co != null ? co.getName() : (src != null ? src.getName() : "Unknown");
            String companySlug = co != null ? co.getSlug() : companyName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");

            payloadItems.add(new PythonNormalizeItem(
                    raw.getId().toString(),
                    companySlug,
                    companyName,
                    raw.getTitle(),
                    raw.getLocation(),
                    raw.getWorkArrangement(),
                    raw.getEmploymentType(),
                    raw.getExperienceLabel(),
                    raw.getSalaryLabel(),
                    raw.getSkillsCsv(),
                    raw.getDescriptionRaw()
            ));
        }

        PythonNormalizeBatchResponse response;
        try {
            response = pythonClient.normalizeBatch(payloadItems);
        } catch (Exception ex) {
            log.warn("Python normalization batch call failed: {}", ex.getMessage());
            for (RawJobRecord raw : pending) {
                recordDlqFailure(raw, "PYTHON_RPC", ex.getMessage());
            }
            return 0;
        }

        int processedCount = 0;
        Instant now = Instant.now();

        if (response != null && response.normalized() != null) {
            for (PythonNormalizedJob norm : response.normalized()) {
                RawJobRecord raw = byId.get(norm.raw_job_record_id());
                if (raw == null) continue;
                try {
                    upsertCanonicalJob(raw, norm, now);
                    raw.setProcessingStatus("NORMALIZED");
                    rawJobRecordRepository.save(raw);
                    processedCount++;
                } catch (Exception ex) {
                    recordDlqFailure(raw, "CANONICAL_UPSERT", ex.getMessage());
                }
            }
        }

        if (response != null && response.failures() != null) {
            for (PythonNormalizeFailure fail : response.failures()) {
                RawJobRecord raw = byId.get(fail.raw_job_record_id());
                if (raw != null) {
                    recordDlqFailure(raw, "NORMALIZATION", fail.error_message());
                }
            }
        }

        return processedCount;
    }

    private void upsertCanonicalJob(RawJobRecord raw, PythonNormalizedJob norm, Instant now) {
        JobSource source = raw.getJobSource();
        Company company = source != null ? source.getCompany() : null;
        String companyName = company != null ? company.getName() : (source != null ? source.getName() : "Unknown");

        // Tier 1: Existing mapping for this raw_job_record_id
        Optional<JobSourceMapping> existingMapping = mappingRepository.findByRawJobRecordId(raw.getId());
        Job job;
        boolean contentChanged = false;

        if (existingMapping.isPresent()) {
            JobSourceMapping mapping = existingMapping.get();
            job = mapping.getJob();
            mapping.setActive(raw.isActiveAtSource());
            mapping.setLastSeenAt(now);
            mappingRepository.save(mapping);
            if (!Objects.equals(job.getContentHash(), raw.getContentHash())) {
                contentChanged = true;
            }
        } else {
            // Tier 2: Deduplicate by canonical_key (company_slug + normalized_title + normalized_city)
            Optional<Job> existingCanonical = jobRepository.findByCanonicalKey(norm.canonical_key());
            boolean isNewJob = existingCanonical.isEmpty();

            if (isNewJob) {
                job = new Job();
                job.setCompany(company);
                job.setCompanyName(companyName);
                job.setCanonicalKey(norm.canonical_key());
                job.setContentHash(raw.getContentHash());
                job.setTitle(raw.getTitle());
                job.setNormalizedTitle(norm.normalized_title());
                job.setLocation(raw.getLocation());
                job.setNormalizedCity(norm.normalized_city());
                job.setWorkArrangement(norm.work_arrangement());
                job.setEmploymentType(norm.employment_type());
                job.setSeniorityLevel(norm.seniority_level());
                job.setExperienceLabel(norm.experience_label());
                job.setSalaryLabel(norm.salary_label());
                job.setDescriptionClean(norm.description_clean());
                job.setApplyUrl(raw.getExternalUrl());
                job.setListingStatus(raw.isActiveAtSource() ? "ACTIVE" : "EXPIRED");
                job.setEnrichmentSource(norm.enrichment_source());
                job.setFirstSeenAt(raw.getFirstSeenAt());
                job.setLastSeenAt(now);
                job = jobRepository.save(job);
                contentChanged = true;
            } else {
                job = existingCanonical.get();
                job.setLastSeenAt(now);
                if (raw.isActiveAtSource()) {
                    job.setListingStatus("ACTIVE");
                }
                job = jobRepository.save(job);
            }

            JobSourceMapping mapping = new JobSourceMapping();
            mapping.setJob(job);
            mapping.setJobSource(source);
            mapping.setRawJobRecord(raw);
            mapping.setExternalUrl(raw.getExternalUrl());
            mapping.setPrimary(isNewJob);
            mapping.setActive(raw.isActiveAtSource());
            mapping.setLastSeenAt(now);
            mappingRepository.save(mapping);
        }

        if (contentChanged) {
            job.setTitle(raw.getTitle());
            job.setContentHash(raw.getContentHash());
            job.setExperienceLabel(norm.experience_label());
            job.setSalaryLabel(norm.salary_label());
            job.setSeniorityLevel(norm.seniority_level());
            job.setDescriptionClean(norm.description_clean());
            job.setLastSeenAt(now);
            job = jobRepository.save(job);

            jobSkillRepository.deleteByJobId(job.getId());
            if (norm.skills() != null) {
                for (String s : norm.skills()) {
                    if (s == null || s.isBlank()) continue;
                    JobSkill js = new JobSkill();
                    js.setJob(job);
                    js.setSkillName(s.trim());
                    js.setNormalizedSkill(s.trim().toLowerCase(Locale.ROOT));
                    js.setRequired(true);
                    jobSkillRepository.save(js);
                }
            }

            jobRequirementRepository.deleteByJobId(job.getId());
            if (norm.requirements() != null) {
                for (PythonNormalizedRequirement req : norm.requirements()) {
                    JobRequirement jr = new JobRequirement();
                    jr.setJob(job);
                    jr.setRequirementType(req.requirement_type());
                    jr.setRequirementText(req.requirement_text());
                    jobRequirementRepository.save(jr);
                }
            }
        }
    }

    private void recordDlqFailure(RawJobRecord raw, String stage, String errorMessage) {
        String safeError = errorMessage != null ? errorMessage : "Unknown normalization error";
        DeadLetterRecord dlq = dlqRepository.findByRawJobRecordId(raw.getId()).orElse(null);
        if (dlq == null) {
            dlq = new DeadLetterRecord();
            dlq.setRawJobRecord(raw);
            dlq.setJobSource(raw.getJobSource());
            dlq.setErrorStage(stage);
            dlq.setErrorMessage(safeError);
            dlq.setRetryCount(1);
            dlq.setStatus("PENDING_RETRY");
        } else {
            int nextRetry = dlq.getRetryCount() + 1;
            dlq.setRetryCount(nextRetry);
            dlq.setErrorStage(stage);
            dlq.setErrorMessage(safeError);
            dlq.setLastAttemptedAt(Instant.now());
            if (nextRetry >= dlq.getMaxRetries()) {
                dlq.setStatus("EXHAUSTED");
                raw.setProcessingStatus("DLQ_EXHAUSTED");
                rawJobRecordRepository.save(raw);
            }
        }
        dlqRepository.save(dlq);
    }

    @Transactional(readOnly = true)
    public List<CanonicalJobDto> listCanonicalJobs(String q, String location) {
        String queryLower = q != null ? q.trim().toLowerCase(Locale.ROOT) : "";
        String locLower = location != null ? location.trim().toLowerCase(Locale.ROOT) : "";

        return jobRepository.findTop200ByListingStatusOrderByLastSeenAtDesc("ACTIVE")
                .stream()
                .filter(job -> {
                    if (!queryLower.isEmpty()) {
                        String hay = (job.getTitle() + " " + job.getCompanyName() + " " +
                                (job.getDescriptionClean() != null ? job.getDescriptionClean() : "")).toLowerCase(Locale.ROOT);
                        if (!hay.contains(queryLower)) return false;
                    }
                    if (!locLower.isEmpty()) {
                        String loc = job.getLocation() != null ? job.getLocation().toLowerCase(Locale.ROOT) : "";
                        if (!loc.contains(locLower)) return false;
                    }
                    return true;
                })
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CanonicalJobDto getJobById(UUID jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Canonical job not found"));
        return toDto(job);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getIngestionStats() {
        return Map.of(
                "activeCanonicalJobs", jobRepository.countByListingStatus("ACTIVE"),
                "expiredCanonicalJobs", jobRepository.countByListingStatus("EXPIRED"),
                "dlqPending", dlqRepository.countByStatus("PENDING_RETRY"),
                "dlqExhausted", dlqRepository.countByStatus("EXHAUSTED")
        );
    }

    private CanonicalJobDto toDto(Job job) {
        Company co = job.getCompany();
        List<String> skills = jobSkillRepository.findByJobId(job.getId())
                .stream()
                .map(JobSkill::getSkillName)
                .toList();
        List<String> reqs = jobRequirementRepository.findByJobId(job.getId())
                .stream()
                .map(JobRequirement::getRequirementText)
                .toList();
        long sourceCount = mappingRepository.countByJobIdAndActiveTrue(job.getId());

        return new CanonicalJobDto(
                job.getId(),
                job.getCompanyName(),
                co != null ? co.getLogoUrl() : null,
                co != null ? co.getCategory() : "GLOBAL_MNC",
                job.getTitle(),
                job.getLocation() != null ? job.getLocation() : "Not mentioned",
                job.getWorkArrangement(),
                job.getEmploymentType(),
                job.getSeniorityLevel(),
                job.getExperienceLabel(),
                job.getSalaryLabel(),
                skills,
                reqs,
                job.getDescriptionClean(),
                job.getApplyUrl(),
                job.getListingStatus(),
                job.getEnrichmentSource(),
                Math.max(1, sourceCount),
                job.getLastSeenAt()
        );
    }
}
