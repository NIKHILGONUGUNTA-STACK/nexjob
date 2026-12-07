package com.nexjob.source.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "job_sources")
public class JobSource {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(nullable = false)
    private String name;

    @Column(name = "source_type", nullable = false, length = 50)
    private String sourceType;

    @Column(name = "ats_provider", length = 50)
    private String atsProvider;

    @Column(name = "ats_company_slug")
    private String atsCompanySlug;

    @Column(name = "board_url", columnDefinition = "TEXT")
    private String boardUrl;

    @Column(name = "api_endpoint", columnDefinition = "TEXT")
    private String apiEndpoint;

    @Column(name = "is_enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "sync_interval_minutes", nullable = false)
    private int syncIntervalMinutes = 60;

    @Column(name = "rate_limit_per_minute", nullable = false)
    private int rateLimitPerMinute = 30;

    @Column(name = "sync_status", nullable = false, length = 30)
    private String syncStatus = "IDLE";

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "last_successful_sync_at")
    private Instant lastSuccessfulSyncAt;

    @Column(name = "consecutive_failure_count", nullable = false)
    private int consecutiveFailureCount = 0;

    @Column(name = "last_error_message", columnDefinition = "TEXT")
    private String lastErrorMessage;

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

    public UUID getId() { return id; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getAtsProvider() { return atsProvider; }
    public void setAtsProvider(String atsProvider) { this.atsProvider = atsProvider; }
    public String getAtsCompanySlug() { return atsCompanySlug; }
    public void setAtsCompanySlug(String atsCompanySlug) { this.atsCompanySlug = atsCompanySlug; }
    public String getBoardUrl() { return boardUrl; }
    public void setBoardUrl(String boardUrl) { this.boardUrl = boardUrl; }
    public String getApiEndpoint() { return apiEndpoint; }
    public void setApiEndpoint(String apiEndpoint) { this.apiEndpoint = apiEndpoint; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public int getSyncIntervalMinutes() { return syncIntervalMinutes; }
    public void setSyncIntervalMinutes(int syncIntervalMinutes) { this.syncIntervalMinutes = syncIntervalMinutes; }
    public int getRateLimitPerMinute() { return rateLimitPerMinute; }
    public void setRateLimitPerMinute(int rateLimitPerMinute) { this.rateLimitPerMinute = rateLimitPerMinute; }
    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }
    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(Instant lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
    public Instant getLastSuccessfulSyncAt() { return lastSuccessfulSyncAt; }
    public void setLastSuccessfulSyncAt(Instant lastSuccessfulSyncAt) { this.lastSuccessfulSyncAt = lastSuccessfulSyncAt; }
    public int getConsecutiveFailureCount() { return consecutiveFailureCount; }
    public void setConsecutiveFailureCount(int consecutiveFailureCount) { this.consecutiveFailureCount = consecutiveFailureCount; }
    public String getLastErrorMessage() { return lastErrorMessage; }
    public void setLastErrorMessage(String lastErrorMessage) { this.lastErrorMessage = lastErrorMessage; }
}
