package com.nexjob.job.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CanonicalJobDto(
    UUID id,
    String companyName,
    String companyLogoUrl,
    String companyCategory,
    String title,
    String location,
    String workArrangement,
    String employmentType,
    String seniorityLevel,
    String experienceLabel,
    String salaryLabel,
    List<String> skills,
    List<String> requirements,
    String descriptionClean,
    String applyUrl,
    String listingStatus,
    String enrichmentSource,
    String hiringTrack,
    String programStatus,
    String tentativeWindow,
    long sourceCount,
    Instant lastSeenAt
) {}
