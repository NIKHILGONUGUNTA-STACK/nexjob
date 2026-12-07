package com.nexjob.source.dto;

import java.util.UUID;

public record CompanyDto(
    UUID id,
    String name,
    String slug,
    String websiteUrl,
    String careersUrl,
    String logoUrl,
    String industry,
    String category,
    String companyType,
    String companyStage,
    String headquarters,
    String hiringCities,
    String priority,
    boolean active
) {}
