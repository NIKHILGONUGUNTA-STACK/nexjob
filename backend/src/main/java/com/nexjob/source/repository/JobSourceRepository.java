package com.nexjob.source.repository;

import com.nexjob.source.entity.JobSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobSourceRepository extends JpaRepository<JobSource, UUID> {
    List<JobSource> findByEnabledTrue();
    List<JobSource> findAllByOrderByNameAsc();
    Optional<JobSource> findBySourceTypeAndAtsCompanySlug(String sourceType, String atsCompanySlug);
}
