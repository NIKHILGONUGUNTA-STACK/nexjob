package com.nexjob.source.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "raw_job_records")
public class RawJobRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "job_source_id", nullable = false)
    private JobSource jobSource;

    @Column(name = "external_job_id", nullable = false)
    private String externalJobId;

    @Column(name = "external_url", nullable = false, columnDefinition = "TEXT")
    private String externalUrl;

    @Column(nullable = false, length = 500)
    private String title;

    @Column
    private String location;

    @Column(name = "work_arrangement", length = 30)
    private String workArrangement;

    @Column(name = "employment_type", length = 30)
    private String employmentType;

    @Column(name = "experience_label", length = 100)
    private String experienceLabel;

    @Column(name = "salary_label", length = 120)
    private String salaryLabel;

    @Column(name = "skills_csv", columnDefinition = "TEXT")
    private String skillsCsv;

    @Column(name = "description_raw", columnDefinition = "TEXT")
    private String descriptionRaw;

    @Column(name = "raw_payload_json", columnDefinition = "TEXT")
    private String rawPayloadJson;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "content_hash", nullable = false, length = 64, columnDefinition = "CHAR(64)")
    private String contentHash;

    @Column(name = "processing_status", nullable = false, length = 30)
    private String processingStatus = "HARVESTED";

    @Column(name = "is_active_at_source", nullable = false)
    private boolean activeAtSource = true;

    @Column(name = "first_seen_at", nullable = false, updatable = false)
    private Instant firstSeenAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    @Column(name = "harvested_at", nullable = false)
    private Instant harvestedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.firstSeenAt = now;
        this.lastSeenAt = now;
        this.harvestedAt = now;
    }

    public UUID getId() { return id; }
    public JobSource getJobSource() { return jobSource; }
    public void setJobSource(JobSource jobSource) { this.jobSource = jobSource; }
    public String getExternalJobId() { return externalJobId; }
    public void setExternalJobId(String externalJobId) { this.externalJobId = externalJobId; }
    public String getExternalUrl() { return externalUrl; }
    public void setExternalUrl(String externalUrl) { this.externalUrl = externalUrl; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getWorkArrangement() { return workArrangement; }
    public void setWorkArrangement(String workArrangement) { this.workArrangement = workArrangement; }
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    public String getExperienceLabel() { return experienceLabel; }
    public void setExperienceLabel(String experienceLabel) { this.experienceLabel = experienceLabel; }
    public String getSalaryLabel() { return salaryLabel; }
    public void setSalaryLabel(String salaryLabel) { this.salaryLabel = salaryLabel; }
    public String getSkillsCsv() { return skillsCsv; }
    public void setSkillsCsv(String skillsCsv) { this.skillsCsv = skillsCsv; }
    public String getDescriptionRaw() { return descriptionRaw; }
    public void setDescriptionRaw(String descriptionRaw) { this.descriptionRaw = descriptionRaw; }
    public String getRawPayloadJson() { return rawPayloadJson; }
    public void setRawPayloadJson(String rawPayloadJson) { this.rawPayloadJson = rawPayloadJson; }
    public String getContentHash() { return contentHash; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }
    public String getProcessingStatus() { return processingStatus; }
    public void setProcessingStatus(String processingStatus) { this.processingStatus = processingStatus; }
    public boolean isActiveAtSource() { return activeAtSource; }
    public void setActiveAtSource(boolean activeAtSource) { this.activeAtSource = activeAtSource; }
    public Instant getFirstSeenAt() { return firstSeenAt; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public void setLastSeenAt(Instant lastSeenAt) { this.lastSeenAt = lastSeenAt; }
    public Instant getHarvestedAt() { return harvestedAt; }
    public void setHarvestedAt(Instant harvestedAt) { this.harvestedAt = harvestedAt; }
}
