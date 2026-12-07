package com.nexjob.job.repository;

import com.nexjob.job.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    Optional<Job> findByCanonicalKey(String canonicalKey);
    List<Job> findTop200ByListingStatusOrderByLastSeenAtDesc(String listingStatus);
    long countByListingStatus(String listingStatus);
}
