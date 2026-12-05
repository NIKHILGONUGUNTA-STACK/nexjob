package com.nexjob.candidate.repository;

import com.nexjob.candidate.entity.CandidatePreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CandidatePreferenceRepository extends JpaRepository<CandidatePreference, UUID> {
    Optional<CandidatePreference> findByCandidateProfileId(UUID candidateProfileId);
}
