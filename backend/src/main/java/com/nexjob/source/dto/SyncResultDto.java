package com.nexjob.source.dto;

public record SyncResultDto(
    String jobSourceId,
    String sourceName,
    String status,
    int fetchedCount,
    int insertedCount,
    int updatedCount,
    int expiredCount,
    String errorMessage
) {}
