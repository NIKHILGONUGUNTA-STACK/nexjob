package com.nexjob.job.dto;

import java.util.List;

public record PagedJobsDto(
    List<CanonicalJobDto> items,
    int page,
    int size,
    long totalElements,
    int totalPages,
    boolean hasNext,
    boolean hasPrevious
) {}
