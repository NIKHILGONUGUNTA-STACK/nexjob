package com.nexjob.candidate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record ExperienceDto(
    UUID id,
    @NotBlank @Size(max = 255) String companyName,
    @NotBlank @Size(max = 255) String jobTitle,
    @Size(max = 255) String location,
    @NotNull LocalDate startDate,
    LocalDate endDate,
    boolean current,
    @Size(max = 4000) String description,
    boolean verifiedByUser
) {}
