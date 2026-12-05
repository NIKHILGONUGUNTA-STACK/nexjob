package com.nexjob.candidate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 255) String headline,
    @Size(max = 4000) String bio,
    @Size(max = 255) String currentLocation,
    @Size(min = 2, max = 2) String countryCode,
    @Size(max = 50) String careerStage,
    @Min(0) Integer totalExperienceMonths,
    @Size(max = 50) String highestEducationLevel,
    @Size(max = 100) String workAuthorizationStatus,
    Boolean requiresVisaSponsorship
) {}
