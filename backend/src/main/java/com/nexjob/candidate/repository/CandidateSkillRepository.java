package com.nexjob.candidate.repository;

import com.nexjob.candidate.entity.CandidateSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateSkillRepository extends JpaRepository<CandidateSkill, UUID> {
    List<CandidateSkill> findByCandidateProfileIdOrderBySkillNameAsc(UUID candidateProfileId);
    Optional<CandidateSkill> findByIdAndCandidateProfileId(UUID id, UUID candidateProfileId);
    boolean existsByCandidateProfileIdAndSkillNameIgnoreCase(UUID candidateProfileId, String skillName);
}
