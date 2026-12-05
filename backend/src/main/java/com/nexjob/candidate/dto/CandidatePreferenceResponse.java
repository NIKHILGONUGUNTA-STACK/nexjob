package com.nexjob.candidate.dto;

import java.math.BigDecimal;
import java.util.List;

public record CandidatePreferenceResponse(
    List<String> preferredJobTitles,
    List<String> preferredLocations,
    List<String> preferredWorkArrangements,
    List<String> preferredEmploymentTypes,
    BigDecimal minimumCompensation,
    String compensationCurrency,
    boolean openToRelocation
) {}
