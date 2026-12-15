package com.nexjob.job.dto;

import java.util.List;

public record JobFacetsDto(
    long totalActive,
    long internshipCount,
    long fullTimeCount,
    long offCampusCount,
    List<String> companies,
    List<String> cities
) {}
