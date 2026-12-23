package com.nexjob.source.service;

import com.nexjob.client.PythonIntelligenceClient;
import com.nexjob.client.PythonIntelligenceClient.PythonHarvestedJob;
import com.nexjob.client.PythonIntelligenceClient.PythonSyncRequest;
import com.nexjob.client.PythonIntelligenceClient.PythonSyncResponse;
import com.nexjob.common.exception.ConflictException;
import com.nexjob.common.exception.ResourceNotFoundException;
import com.nexjob.job.entity.Job;
import com.nexjob.job.repository.JobRepository;
import com.nexjob.job.repository.JobSourceMappingRepository;
import com.nexjob.source.dto.*;
import com.nexjob.source.entity.Company;
import com.nexjob.source.entity.JobSource;
import com.nexjob.source.entity.RawJobRecord;
import com.nexjob.source.repository.CompanyRepository;
import com.nexjob.source.repository.JobSourceRepository;
import com.nexjob.source.repository.RawJobRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class JobSourceSyncService {

    private static final Logger log = LoggerFactory.getLogger(JobSourceSyncService.class);

    private final CompanyRepository companyRepository;
    private final JobSourceRepository jobSourceRepository;
    private final RawJobRecordRepository rawJobRecordRepository;
    private final JobSourceMappingRepository jobSourceMappingRepository;
    private final JobRepository jobRepository;
    private final PythonIntelligenceClient pythonClient;
    private final ObjectProvider<JobSourceSyncService> selfProvider;
    private final ExecutorService syncExecutor = Executors.newFixedThreadPool(6);

    public JobSourceSyncService(
            CompanyRepository companyRepository,
            JobSourceRepository jobSourceRepository,
            RawJobRecordRepository rawJobRecordRepository,
            JobSourceMappingRepository jobSourceMappingRepository,
            JobRepository jobRepository,
            PythonIntelligenceClient pythonClient,
            ObjectProvider<JobSourceSyncService> selfProvider) {
        this.companyRepository = companyRepository;
        this.jobSourceRepository = jobSourceRepository;
        this.rawJobRecordRepository = rawJobRecordRepository;
        this.jobSourceMappingRepository = jobSourceMappingRepository;
        this.jobRepository = jobRepository;
        this.pythonClient = pythonClient;
        this.selfProvider = selfProvider;
    }

    /**
     * Autonomous background scheduler running every 30 minutes (1,800,000 ms)
     * to sync enabled job sources concurrently and expire closed listings.
     */
    @Scheduled(fixedDelayString = "${app.ingestion.poll-interval-ms:1800000}", initialDelay = 10000)
    public void scheduledSourceSync() {
        List<JobSource> enabledSources = jobSourceRepository.findByEnabledTrue();
        Instant now = Instant.now();
        List<JobSource> fastDue = enabledSources.stream()
                .filter(s -> !"AGENT_CAREER_PAGE".equals(s.getSourceType()))
                .filter(s -> s.getLastSyncedAt() == null
                        || s.getLastSyncedAt().plus(s.getSyncIntervalMinutes(), ChronoUnit.MINUTES).isBefore(now))
                .toList();

        List<JobSource> agentDue = enabledSources.stream()
                .filter(s -> "AGENT_CAREER_PAGE".equals(s.getSourceType()))
                .filter(s -> s.getLastSyncedAt() == null
                        || s.getLastSyncedAt().plus(s.getSyncIntervalMinutes(), ChronoUnit.MINUTES).isBefore(now))
                .sorted(Comparator.comparing(JobSource::getLastSyncedAt, Comparator.nullsFirst(Comparator.naturalOrder())))
                .limit(35)
                .toList();

        List<JobSource> dueSources = new ArrayList<>(fastDue.size() + agentDue.size());
        dueSources.addAll(fastDue);
        dueSources.addAll(agentDue);

        log.info("Running scheduled 30-60 min ingestion check: {} fast + {} career-agent sources due (out of {} enabled).",
                fastDue.size(), agentDue.size(), enabledSources.size());
        if (dueSources.isEmpty()) {
            return;
        }

        JobSourceSyncService proxy = selfProvider.getObject();
        List<CompletableFuture<Void>> futures = dueSources.stream()
                .map(source -> CompletableFuture.runAsync(() -> {
                    try {
                        proxy.syncSource(source.getId());
                    } catch (Exception ex) {
                        log.warn("Scheduled sync failed for source {}: {}", source.getName(), ex.getMessage());
                    }
                }, syncExecutor))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        log.info("Completed scheduled 60-min ingestion across {} due sources.", dueSources.size());
    }

    @Transactional
    public SyncResultDto syncSource(UUID sourceId) {
        JobSource source = jobSourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Job source not found"));

        source.setSyncStatus("SYNCING");
        source.setLastSyncedAt(Instant.now());
        jobSourceRepository.save(source);

        try {
            PythonSyncResponse response = pythonClient.syncSource(new PythonSyncRequest(
                    source.getId().toString(),
                    source.getSourceType(),
                    source.getAtsCompanySlug(),
                    source.getApiEndpoint(),
                    source.getBoardUrl()
            ));

            List<PythonHarvestedJob> harvested = response != null && response.jobs() != null
                    ? response.jobs()
                    : List.of();

            int inserted = 0;
            int updated = 0;
            Set<String> seenExternalIds = new HashSet<>();
            Instant now = Instant.now();

            for (PythonHarvestedJob item : harvested) {
                seenExternalIds.add(item.external_job_id());
                Optional<RawJobRecord> existingOpt = rawJobRecordRepository
                        .findByJobSourceIdAndExternalJobId(source.getId(), item.external_job_id());

                if (existingOpt.isPresent()) {
                    RawJobRecord existing = existingOpt.get();
                    existing.setLastSeenAt(now);
                    existing.setActiveAtSource(true);
                    if (!Objects.equals(existing.getContentHash(), item.content_hash())) {
                        applyHarvestedFields(existing, item);
                        existing.setHarvestedAt(now);
                        updated++;
                    }
                    rawJobRecordRepository.save(existing);
                } else {
                    RawJobRecord record = new RawJobRecord();
                    record.setJobSource(source);
                    record.setExternalJobId(item.external_job_id());
                    applyHarvestedFields(record, item);
                    rawJobRecordRepository.save(record);
                    inserted++;
                }
            }

            // Expire any previously active jobs from this source that are no longer present
            int expired = 0;
            List<RawJobRecord> previouslyActive = rawJobRecordRepository.findByJobSourceIdAndActiveAtSourceTrue(source.getId());
            for (RawJobRecord activeRecord : previouslyActive) {
                if (!seenExternalIds.contains(activeRecord.getExternalJobId())) {
                    activeRecord.setActiveAtSource(false);
                    activeRecord.setProcessingStatus("EXPIRED");
                    rawJobRecordRepository.save(activeRecord);
                    jobSourceMappingRepository.findByRawJobRecordId(activeRecord.getId()).ifPresent(mapping -> {
                        if (mapping.isActive()) {
                            mapping.setActive(false);
                            jobSourceMappingRepository.save(mapping);
                        }
                        Job canonical = mapping.getJob();
                        if (canonical != null && "ACTIVE".equals(canonical.getListingStatus())
                                && jobSourceMappingRepository.countByJobIdAndActiveTrue(canonical.getId()) == 0) {
                            canonical.setListingStatus("EXPIRED");
                            jobRepository.save(canonical);
                        }
                    });
                    expired++;
                }
            }

            source.setSyncStatus("HEALTHY");
            source.setLastSuccessfulSyncAt(now);
            source.setConsecutiveFailureCount(0);
            source.setLastErrorMessage(null);
            jobSourceRepository.save(source);

            return new SyncResultDto(
                    source.getId().toString(),
                    source.getName(),
                    "HEALTHY",
                    harvested.size(),
                    inserted,
                    updated,
                    expired,
                    null
            );
        } catch (Exception ex) {
            source.setSyncStatus("DEGRADED");
            source.setConsecutiveFailureCount(source.getConsecutiveFailureCount() + 1);
            source.setLastErrorMessage(ex.getMessage());
            jobSourceRepository.save(source);

            return new SyncResultDto(
                    source.getId().toString(),
                    source.getName(),
                    "DEGRADED",
                    0, 0, 0, 0,
                    ex.getMessage()
            );
        }
    }

    @Transactional(readOnly = true)
    public List<CompanyDto> listCompanies(String category, String priority, String q) {
        String cleanQ = q == null ? "" : q.trim().toLowerCase();
        return companyRepository.findAllByOrderByPriorityAscNameAsc().stream()
                .filter(c -> category == null || category.isBlank() || c.getCategory().equalsIgnoreCase(category))
                .filter(c -> priority == null || priority.isBlank() || c.getPriority().equalsIgnoreCase(priority))
                .filter(c -> cleanQ.isEmpty() || c.getName().toLowerCase().contains(cleanQ)
                        || (c.getHiringCities() != null && c.getHiringCities().toLowerCase().contains(cleanQ)))
                .map(c -> new CompanyDto(
                        c.getId(), c.getName(), c.getSlug(), c.getWebsiteUrl(), c.getCareersUrl(),
                        c.getLogoUrl(), c.getIndustry(), c.getCategory(), c.getCompanyType(),
                        c.getCompanyStage(), c.getHeadquarters(), c.getHiringCities(),
                        c.getPriority(), c.isActive()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobSourceDto> listSources() {
        return jobSourceRepository.findAllByOrderByNameAsc().stream()
                .map(s -> new JobSourceDto(
                        s.getId(),
                        s.getCompany() != null ? s.getCompany().getId() : null,
                        s.getCompany() != null ? s.getCompany().getName() : s.getName(),
                        s.getCompany() != null ? s.getCompany().getLogoUrl() : null,
                        s.getName(),
                        s.getSourceType(),
                        s.getAtsProvider(),
                        s.getAtsCompanySlug(),
                        s.getBoardUrl(),
                        s.isEnabled(),
                        s.getSyncIntervalMinutes(),
                        s.getSyncStatus(),
                        s.getLastSyncedAt(),
                        s.getLastSuccessfulSyncAt(),
                        s.getConsecutiveFailureCount(),
                        s.getLastErrorMessage(),
                        rawJobRecordRepository.countByJobSourceIdAndActiveAtSourceTrue(s.getId())
                ))
                .toList();
    }

    @Transactional
    public JobSourceDto createSource(CreateJobSourceRequest req) {
        if (req.atsCompanySlug() != null && !req.atsCompanySlug().isBlank()) {
            jobSourceRepository.findBySourceTypeAndAtsCompanySlug(req.sourceType(), req.atsCompanySlug().trim())
                    .ifPresent(existing -> {
                        throw new ConflictException("A source with this ATS type and slug already exists");
                    });
        }

        JobSource source = new JobSource();
        if (req.companyId() != null) {
            Company company = companyRepository.findById(req.companyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
            source.setCompany(company);
        }
        source.setName(req.name().trim());
        source.setSourceType(req.sourceType().trim());
        source.setAtsProvider(req.atsProvider() != null ? req.atsProvider().trim() : req.sourceType().replace("ATS_", ""));
        source.setAtsCompanySlug(req.atsCompanySlug() != null ? req.atsCompanySlug().trim() : null);
        source.setBoardUrl(req.boardUrl());
        source.setApiEndpoint(req.apiEndpoint());
        source.setSyncIntervalMinutes(req.syncIntervalMinutes() != null ? req.syncIntervalMinutes() : 60);
        source.setEnabled(true);

        JobSource saved = jobSourceRepository.save(source);
        return new JobSourceDto(
                saved.getId(),
                saved.getCompany() != null ? saved.getCompany().getId() : null,
                saved.getCompany() != null ? saved.getCompany().getName() : saved.getName(),
                saved.getCompany() != null ? saved.getCompany().getLogoUrl() : null,
                saved.getName(), saved.getSourceType(), saved.getAtsProvider(),
                saved.getAtsCompanySlug(), saved.getBoardUrl(), saved.isEnabled(),
                saved.getSyncIntervalMinutes(), saved.getSyncStatus(),
                saved.getLastSyncedAt(), saved.getLastSuccessfulSyncAt(),
                saved.getConsecutiveFailureCount(), saved.getLastErrorMessage(), 0L
        );
    }

    @Transactional(readOnly = true)
    public List<HarvestedJobListingDto> listActiveHarvestedJobs(String q, String location) {
        String cleanQ = q == null ? "" : q.trim().toLowerCase();
        String cleanLoc = location == null ? "" : location.trim().toLowerCase();

        return rawJobRecordRepository.findTop200ByActiveAtSourceTrueOrderByLastSeenAtDesc().stream()
                .filter(r -> cleanQ.isEmpty()
                        || r.getTitle().toLowerCase().contains(cleanQ)
                        || (r.getSkillsCsv() != null && r.getSkillsCsv().toLowerCase().contains(cleanQ))
                        || (r.getJobSource().getCompany() != null
                            && r.getJobSource().getCompany().getName().toLowerCase().contains(cleanQ)))
                .filter(r -> cleanLoc.isEmpty()
                        || (r.getLocation() != null && r.getLocation().toLowerCase().contains(cleanLoc)))
                .map(r -> {
                    Company co = r.getJobSource().getCompany();
                    List<String> skills = (r.getSkillsCsv() == null || r.getSkillsCsv().isBlank())
                            ? List.of()
                            : Arrays.stream(r.getSkillsCsv().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
                    return new HarvestedJobListingDto(
                            r.getId(),
                            co != null ? co.getName() : r.getJobSource().getName(),
                            co != null ? co.getLogoUrl() : null,
                            co != null ? co.getCategory() : "GENERAL",
                            r.getTitle(),
                            r.getLocation() != null ? r.getLocation() : "Not mentioned",
                            r.getWorkArrangement() != null ? r.getWorkArrangement() : "ON_SITE",
                            r.getEmploymentType() != null ? r.getEmploymentType() : "FULL_TIME",
                            r.getExperienceLabel() != null ? r.getExperienceLabel() : "Not mentioned",
                            r.getSalaryLabel() != null ? r.getSalaryLabel() : "Not mentioned",
                            skills,
                            r.getDescriptionRaw() != null ? r.getDescriptionRaw() : "",
                            r.getExternalUrl(),
                            r.getFirstSeenAt(),
                            r.getLastSeenAt()
                    );
                })
                .toList();
    }

    private void applyHarvestedFields(RawJobRecord record, PythonHarvestedJob item) {
        record.setExternalUrl(item.external_url());
        record.setTitle(item.title());
        record.setLocation(item.location());
        record.setWorkArrangement(item.work_arrangement());
        record.setEmploymentType(item.employment_type());
        record.setExperienceLabel(item.experience_label());
        record.setSalaryLabel(item.salary_label());
        record.setSkillsCsv(item.skills() != null ? String.join(",", item.skills()) : "");
        record.setDescriptionRaw(item.description_raw());
        record.setRawPayloadJson(item.raw_payload_json());
        record.setContentHash(item.content_hash());
        record.setProcessingStatus("HARVESTED");
        record.setActiveAtSource(true);
    }
}
