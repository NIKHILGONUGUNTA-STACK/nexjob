package com.nexjob.candidate.entity;

import com.nexjob.auth.entity.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "candidate_profiles")
public class CandidateProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 255)
    private String headline;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "current_location", length = 255)
    private String currentLocation;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "country_code", length = 2, columnDefinition = "CHAR(2)")
    private String countryCode;

    @Column(name = "career_stage", length = 50)
    private String careerStage;

    @Column(name = "total_experience_months", nullable = false)
    private int totalExperienceMonths = 0;

    @Column(name = "highest_education_level", length = 50)
    private String highestEducationLevel;

    @Column(name = "work_authorization_status", length = 100)
    private String workAuthorizationStatus;

    @Column(name = "requires_visa_sponsorship")
    private Boolean requiresVisaSponsorship;

    @Column(name = "profile_completeness_percentage", nullable = false)
    private int profileCompletenessPercentage = 0;

    @Version
    private Long version;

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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getCareerStage() {
        return careerStage;
    }

    public void setCareerStage(String careerStage) {
        this.careerStage = careerStage;
    }

    public int getTotalExperienceMonths() {
        return totalExperienceMonths;
    }

    public void setTotalExperienceMonths(int totalExperienceMonths) {
        this.totalExperienceMonths = totalExperienceMonths;
    }

    public String getHighestEducationLevel() {
        return highestEducationLevel;
    }

    public void setHighestEducationLevel(String highestEducationLevel) {
        this.highestEducationLevel = highestEducationLevel;
    }

    public String getWorkAuthorizationStatus() {
        return workAuthorizationStatus;
    }

    public void setWorkAuthorizationStatus(String workAuthorizationStatus) {
        this.workAuthorizationStatus = workAuthorizationStatus;
    }

    public Boolean getRequiresVisaSponsorship() {
        return requiresVisaSponsorship;
    }

    public void setRequiresVisaSponsorship(Boolean requiresVisaSponsorship) {
        this.requiresVisaSponsorship = requiresVisaSponsorship;
    }

    public int getProfileCompletenessPercentage() {
        return profileCompletenessPercentage;
    }

    public void setProfileCompletenessPercentage(int profileCompletenessPercentage) {
        this.profileCompletenessPercentage = profileCompletenessPercentage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
