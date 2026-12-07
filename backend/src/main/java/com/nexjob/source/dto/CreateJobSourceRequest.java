package com.nexjob.source.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CreateJobSourceRequest(
    UUID companyId,
    @NotBlank String name,
    @NotBlank String sourceType,
    String atsProvider,
    String atsCompanySlug,
    String boardUrl,
    String apiEndpoint,
    Integer syncIntervalMinutes
) {}
