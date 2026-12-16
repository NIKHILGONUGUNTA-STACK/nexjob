package com.nexjob.job.entity;

import com.nexjob.source.entity.Company;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "canonical_key", nullable = false, unique = true, length = 64)
    private String canonicalKey;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "content_hash", nullable = false, length = 64, columnDefinition = "CHAR(64)")
    private String contentHash;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(name = "normalized_title", nullable = false, length = 300)
    private String normalizedTitle;

    @Column
    private String location;

    @Column(name = "normalized_city", length = 150)
    private String normalizedCity;

    @Column(name = "work_arrangement", nullable = false, length = 30)
    private String workArrangement = "ON_SITE";

    @Column(name = "employment_type", nullable = false, length = 30)
    private String employmentType = "FULL_TIME";

    @Column(name = "seniority_level", nullable = false, length = 40)
    private String seniorityLevel = "MID_LEVEL";

    @Column(name = "experience_label", nullable = false, length = 100)
    private String experienceLabel = "Not mentioned";

    @Column(name = "salary_label", nullable = false, length = 120)
    private String salaryLabel = "Not mentioned";

    @Column(name = "description_clean", columnDefinition = "TEXT")
    private String descriptionClean;

    @Column(name = "apply_url", nullable = false, columnDefinition = "TEXT")
    private String applyUrl;

    @Column(name = "listing_status", nullable = false, length = 30)
    private String listingStatus = "ACTIVE";

    @Column(name = "enrichment_source", nullable = false, length = 30)
    private String enrichmentSource = "DETERMINISTIC";

    @Column(name = "hiring_track", nullable = false, length = 30)
    private String hiringTrack = "REGULAR";

    @Column(name = "program_status", length = 30)
    private String programStatus;

    @Column(name = "tentative_window", length = 120)
    private String tentativeWindow;

    @Column(name = "first_seen_at", nullable = false, updatable = false)
    private Instant firstSeenAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.firstSeenAt = this.firstSeenAt != null ? this.firstSeenAt : now;
        this.lastSeenAt = now;
        this.publishedAt = this.publishedAt != null ? this.publishedAt : now;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getCanonicalKey() { return canonicalKey; }
    public void setCanonicalKey(String canonicalKey) { this.canonicalKey = canonicalKey; }
    public String getContentHash() { return contentHash; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getNormalizedTitle() { return normalizedTitle; }
    public void setNormalizedTitle(String normalizedTitle) { this.normalizedTitle = normalizedTitle; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getNormalizedCity() { return normalizedCity; }
    public void setNormalizedCity(String normalizedCity) { this.normalizedCity = normalizedCity; }
    public String getWorkArrangement() { return workArrangement; }
    public void setWorkArrangement(String workArrangement) { this.workArrangement = workArrangement; }
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    public String getSeniorityLevel() { return seniorityLevel; }
    public void setSeniorityLevel(String seniorityLevel) { this.seniorityLevel = seniorityLevel; }
    public String getExperienceLabel() { return experienceLabel; }
    public void setExperienceLabel(String experienceLabel) { this.experienceLabel = experienceLabel; }
    public String getSalaryLabel() { return salaryLabel; }
    public void setSalaryLabel(String salaryLabel) { this.salaryLabel = salaryLabel; }
    public String getDescriptionClean() { return descriptionClean; }
    public void setDescriptionClean(String descriptionClean) { this.descriptionClean = descriptionClean; }
    public String getApplyUrl() { return applyUrl; }
    public void setApplyUrl(String applyUrl) { this.applyUrl = applyUrl; }
    public String getListingStatus() { return listingStatus; }
    public void setListingStatus(String listingStatus) { this.listingStatus = listingStatus; }
    public String getEnrichmentSource() { return enrichmentSource; }
    public void setEnrichmentSource(String enrichmentSource) { this.enrichmentSource = enrichmentSource; }
    public String getHiringTrack() { return hiringTrack; }
    public void setHiringTrack(String hiringTrack) { this.hiringTrack = hiringTrack; }
    public String getProgramStatus() { return programStatus; }
    public void setProgramStatus(String programStatus) { this.programStatus = programStatus; }
    public String getTentativeWindow() { return tentativeWindow; }
    public void setTentativeWindow(String tentativeWindow) { this.tentativeWindow = tentativeWindow; }
    public Instant getFirstSeenAt() { return firstSeenAt; }
    public void setFirstSeenAt(Instant firstSeenAt) { this.firstSeenAt = firstSeenAt; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public void setLastSeenAt(Instant lastSeenAt) { this.lastSeenAt = lastSeenAt; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}
