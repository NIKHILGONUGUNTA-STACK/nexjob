package com.nexjob.candidate.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record UpdatePreferenceRequest(
    List<String> preferredJobTitles,
    List<String> preferredLocations,
    List<String> preferredWorkArrangements,
    List<String> preferredEmploymentTypes,
    @DecimalMin("0.0") BigDecimal minimumCompensation,
    @Size(min = 3, max = 3) String compensationCurrency,
    Boolean openToRelocation
) {}
