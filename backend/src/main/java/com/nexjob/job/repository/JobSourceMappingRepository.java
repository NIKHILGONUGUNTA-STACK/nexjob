package com.nexjob.job.repository;

import com.nexjob.job.entity.JobSourceMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobSourceMappingRepository extends JpaRepository<JobSourceMapping, UUID> {
    Optional<JobSourceMapping> findByRawJobRecordId(UUID rawJobRecordId);
    List<JobSourceMapping> findByJobId(UUID jobId);
    long countByJobIdAndActiveTrue(UUID jobId);
}
