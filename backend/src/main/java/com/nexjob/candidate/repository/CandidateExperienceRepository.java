package com.nexjob.candidate.repository;

import com.nexjob.candidate.entity.CandidateExperience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateExperienceRepository extends JpaRepository<CandidateExperience, UUID> {
    List<CandidateExperience> findByCandidateProfileIdOrderByStartDateDesc(UUID candidateProfileId);
    Optional<CandidateExperience> findByIdAndCandidateProfileId(UUID id, UUID candidateProfileId);
}
