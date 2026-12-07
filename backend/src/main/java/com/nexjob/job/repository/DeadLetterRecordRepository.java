package com.nexjob.job.repository;

import com.nexjob.job.entity.DeadLetterRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeadLetterRecordRepository extends JpaRepository<DeadLetterRecord, UUID> {
    Optional<DeadLetterRecord> findByRawJobRecordId(UUID rawJobRecordId);
    List<DeadLetterRecord> findTop100ByOrderByLastAttemptedAtDesc();
    long countByStatus(String status);
}
