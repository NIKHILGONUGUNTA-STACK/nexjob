package com.nexjob.source.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record HarvestedJobListingDto(
    UUID id,
    String companyName,
    String companyLogoUrl,
    String companyCategory,
    String title,
    String location,
    String workArrangement,
    String employmentType,
    String experienceLabel,
    String salaryLabel,
    List<String> skills,
    String descriptionRaw,
    String externalUrl,
    Instant firstSeenAt,
    Instant lastSeenAt
) {}
