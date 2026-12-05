package com.nexjob.candidate.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record SkillDto(
    UUID id,
    @NotBlank @Size(max = 100) String skillName,
    @Size(max = 50) String proficiencyLevel,
    @DecimalMin("0.0") BigDecimal yearsOfExperience,
    boolean verifiedByUser
) {}
