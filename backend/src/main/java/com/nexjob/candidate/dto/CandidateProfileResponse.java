package com.nexjob.candidate.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CandidateProfileResponse(
    UUID id,
    UUID userId,
    String email,
    String firstName,
    String lastName,
    String headline,
    String bio,
    String currentLocation,
    String countryCode,
    String careerStage,
    int totalExperienceMonths,
    String highestEducationLevel,
    String workAuthorizationStatus,
    Boolean requiresVisaSponsorship,
    int profileCompletenessPercentage,
    CandidatePreferenceResponse preferences,
    List<EducationDto> educations,
    List<ExperienceDto> experiences,
    List<SkillDto> skills,
    Instant updatedAt
) {}
