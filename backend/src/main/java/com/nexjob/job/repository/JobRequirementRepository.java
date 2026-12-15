package com.nexjob.job.repository;

import com.nexjob.job.entity.JobRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobRequirementRepository extends JpaRepository<JobRequirement, UUID> {
    List<JobRequirement> findByJobId(UUID jobId);
    List<JobRequirement> findByJobIdIn(List<UUID> jobIds);
    void deleteByJobId(UUID jobId);
}
