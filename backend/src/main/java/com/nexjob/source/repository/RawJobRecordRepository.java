package com.nexjob.source.repository;

import com.nexjob.source.entity.RawJobRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RawJobRecordRepository extends JpaRepository<RawJobRecord, UUID> {
    Optional<RawJobRecord> findByJobSourceIdAndExternalJobId(UUID jobSourceId, String externalJobId);
    List<RawJobRecord> findByJobSourceIdAndActiveAtSourceTrue(UUID jobSourceId);
    List<RawJobRecord> findTop200ByActiveAtSourceTrueOrderByLastSeenAtDesc();
    long countByJobSourceIdAndActiveAtSourceTrue(UUID jobSourceId);
    List<RawJobRecord> findTop100ByProcessingStatusInAndActiveAtSourceTrueOrderByLastSeenAtDesc(List<String> statuses);
}
