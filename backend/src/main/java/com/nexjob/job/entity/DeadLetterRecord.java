package com.nexjob.job.entity;

import com.nexjob.source.entity.JobSource;
import com.nexjob.source.entity.RawJobRecord;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dead_letter_records")
public class DeadLetterRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_job_record_id")
    private RawJobRecord rawJobRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_source_id")
    private JobSource jobSource;

    @Column(name = "error_stage", nullable = false, length = 60)
    private String errorStage;

    @Column(name = "error_message", nullable = false, columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private int retryCount = 1;

    @Column(name = "max_retries", nullable = false)
    private int maxRetries = 3;

    @Column(nullable = false, length = 30)
    private String status = "PENDING_RETRY";

    @Column(name = "last_attempted_at", nullable = false)
    private Instant lastAttemptedAt = Instant.now();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.lastAttemptedAt = this.createdAt;
    }

    public UUID getId() { return id; }
    public RawJobRecord getRawJobRecord() { return rawJobRecord; }
    public void setRawJobRecord(RawJobRecord rawJobRecord) { this.rawJobRecord = rawJobRecord; }
    public JobSource getJobSource() { return jobSource; }
    public void setJobSource(JobSource jobSource) { this.jobSource = jobSource; }
    public String getErrorStage() { return errorStage; }
    public void setErrorStage(String errorStage) { this.errorStage = errorStage; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getLastAttemptedAt() { return lastAttemptedAt; }
    public void setLastAttemptedAt(Instant lastAttemptedAt) { this.lastAttemptedAt = lastAttemptedAt; }
}
