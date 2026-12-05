package com.nexjob.candidate.repository;

import com.nexjob.candidate.entity.CandidateEducation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateEducationRepository extends JpaRepository<CandidateEducation, UUID> {
    List<CandidateEducation> findByCandidateProfileIdOrderByEndYearDesc(UUID candidateProfileId);
    Optional<CandidateEducation> findByIdAndCandidateProfileId(UUID id, UUID candidateProfileId);
}
