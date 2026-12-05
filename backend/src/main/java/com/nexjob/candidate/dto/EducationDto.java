package com.nexjob.candidate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record EducationDto(
    UUID id,
    @NotBlank @Size(max = 255) String institutionName,
    @NotBlank @Size(max = 150) String degree,
    @Size(max = 150) String fieldOfStudy,
    Integer startYear,
    Integer endYear,
    @Size(max = 50) String gradeOrCgpa,
    boolean verifiedByUser
) {}
