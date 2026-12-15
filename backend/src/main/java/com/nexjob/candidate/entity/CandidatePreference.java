package com.nexjob.candidate.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "candidate_preferences")
public class CandidatePreference {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_profile_id", nullable = false, unique = true)
    private CandidateProfile candidateProfile;

    @Column(name = "preferred_job_titles", columnDefinition = "TEXT")
    private String preferredJobTitles;

    @Column(name = "preferred_locations", columnDefinition = "TEXT")
    private String preferredLocations;

    @Column(name = "preferred_work_arrangements", columnDefinition = "TEXT")
    private String preferredWorkArrangements;

    @Column(name = "preferred_employment_types", columnDefinition = "TEXT")
    private String preferredEmploymentTypes;

    @Column(name = "minimum_compensation", precision = 14, scale = 2)
    private BigDecimal minimumCompensation;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "compensation_currency", length = 3, columnDefinition = "CHAR(3)")
    private String compensationCurrency = "USD";

    @Column(name = "open_to_relocation", nullable = false)
    private boolean openToRelocation = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public CandidateProfile getCandidateProfile() {
        return candidateProfile;
    }

    public void setCandidateProfile(CandidateProfile candidateProfile) {
        this.candidateProfile = candidateProfile;
    }

    public String getPreferredJobTitles() {
        return preferredJobTitles;
    }

    public void setPreferredJobTitles(String preferredJobTitles) {
        this.preferredJobTitles = preferredJobTitles;
    }

    public String getPreferredLocations() {
        return preferredLocations;
    }

    public void setPreferredLocations(String preferredLocations) {
        this.preferredLocations = preferredLocations;
    }

    public String getPreferredWorkArrangements() {
        return preferredWorkArrangements;
    }

    public void setPreferredWorkArrangements(String preferredWorkArrangements) {
        this.preferredWorkArrangements = preferredWorkArrangements;
    }

    public String getPreferredEmploymentTypes() {
        return preferredEmploymentTypes;
    }

    public void setPreferredEmploymentTypes(String preferredEmploymentTypes) {
        this.preferredEmploymentTypes = preferredEmploymentTypes;
    }

    public BigDecimal getMinimumCompensation() {
        return minimumCompensation;
    }

    public void setMinimumCompensation(BigDecimal minimumCompensation) {
        this.minimumCompensation = minimumCompensation;
    }

    public String getCompensationCurrency() {
        return compensationCurrency;
    }

    public void setCompensationCurrency(String compensationCurrency) {
        this.compensationCurrency = compensationCurrency;
    }

    public boolean isOpenToRelocation() {
        return openToRelocation;
    }

    public void setOpenToRelocation(boolean openToRelocation) {
        this.openToRelocation = openToRelocation;
    }
}
