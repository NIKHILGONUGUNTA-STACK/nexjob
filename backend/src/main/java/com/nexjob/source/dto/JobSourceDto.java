package com.nexjob.source.dto;

import java.time.Instant;
import java.util.UUID;

public record JobSourceDto(
    UUID id,
    UUID companyId,
    String companyName,
    String companyLogoUrl,
    String name,
    String sourceType,
    String atsProvider,
    String atsCompanySlug,
    String boardUrl,
    boolean enabled,
    int syncIntervalMinutes,
    String syncStatus,
    Instant lastSyncedAt,
    Instant lastSuccessfulSyncAt,
    int consecutiveFailureCount,
    String lastErrorMessage,
    long activeJobCount
) {}
