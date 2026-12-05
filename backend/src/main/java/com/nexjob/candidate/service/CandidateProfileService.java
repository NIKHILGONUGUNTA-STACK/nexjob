package com.nexjob.candidate.service;

import com.nexjob.candidate.dto.*;
import com.nexjob.candidate.entity.*;
import com.nexjob.candidate.repository.*;
import com.nexjob.common.exception.ConflictException;
import com.nexjob.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class CandidateProfileService {

    private final CandidateProfileRepository profileRepository;
    private final CandidatePreferenceRepository preferenceRepository;
    private final CandidateEducationRepository educationRepository;
    private final CandidateExperienceRepository experienceRepository;
    private final CandidateSkillRepository skillRepository;

    public CandidateProfileService(
            CandidateProfileRepository profileRepository,
            CandidatePreferenceRepository preferenceRepository,
            CandidateEducationRepository educationRepository,
            CandidateExperienceRepository experienceRepository,
            CandidateSkillRepository skillRepository) {
        this.profileRepository = profileRepository;
        this.preferenceRepository = preferenceRepository;
        this.educationRepository = educationRepository;
        this.experienceRepository = experienceRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public CandidateProfileResponse getProfile(UUID userId) {
        CandidateProfile profile = getOwnedProfile(userId);
        return buildFullResponse(profile);
    }

    @Transactional
    public CandidateProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        CandidateProfile profile = getOwnedProfile(userId);

        if (request.headline() != null) profile.setHeadline(request.headline().trim());
        if (request.bio() != null) profile.setBio(request.bio().trim());
        if (request.currentLocation() != null) profile.setCurrentLocation(request.currentLocation().trim());
        if (request.countryCode() != null) profile.setCountryCode(request.countryCode().toUpperCase());
        if (request.careerStage() != null) profile.setCareerStage(request.careerStage());
        if (request.totalExperienceMonths() != null) profile.setTotalExperienceMonths(request.totalExperienceMonths());
        if (request.highestEducationLevel() != null) profile.setHighestEducationLevel(request.highestEducationLevel());
        if (request.workAuthorizationStatus() != null) profile.setWorkAuthorizationStatus(request.workAuthorizationStatus());
        if (request.requiresVisaSponsorship() != null) profile.setRequiresVisaSponsorship(request.requiresVisaSponsorship());

        recalculateCompleteness(profile);
        profileRepository.save(profile);
        return buildFullResponse(profile);
    }

    @Transactional(readOnly = true)
    public CandidatePreferenceResponse getPreferences(UUID userId) {
        CandidateProfile profile = getOwnedProfile(userId);
        CandidatePreference pref = preferenceRepository.findByCandidateProfileId(profile.getId())
                .orElseGet(() -> {
                    CandidatePreference empty = new CandidatePreference();
                    empty.setCandidateProfile(profile);
                    return empty;
                });
        return toPreferenceResponse(pref);
    }

    @Transactional
    public CandidatePreferenceResponse updatePreferences(UUID userId, UpdatePreferenceRequest request) {
        CandidateProfile profile = getOwnedProfile(userId);
        CandidatePreference pref = preferenceRepository.findByCandidateProfileId(profile.getId())
                .orElseGet(() -> {
                    CandidatePreference created = new CandidatePreference();
                    created.setCandidateProfile(profile);
                    return created;
                });

        if (request.preferredJobTitles() != null) pref.setPreferredJobTitles(joinCsv(request.preferredJobTitles()));
        if (request.preferredLocations() != null) pref.setPreferredLocations(joinCsv(request.preferredLocations()));
        if (request.preferredWorkArrangements() != null) pref.setPreferredWorkArrangements(joinCsv(request.preferredWorkArrangements()));
        if (request.preferredEmploymentTypes() != null) pref.setPreferredEmploymentTypes(joinCsv(request.preferredEmploymentTypes()));
        if (request.minimumCompensation() != null) pref.setMinimumCompensation(request.minimumCompensation());
        if (request.compensationCurrency() != null) pref.setCompensationCurrency(request.compensationCurrency().toUpperCase());
        if (request.openToRelocation() != null) pref.setOpenToRelocation(request.openToRelocation());

        CandidatePreference saved = preferenceRepository.save(pref);
        recalculateCompleteness(profile);
        profileRepository.save(profile);
        return toPreferenceResponse(saved);
    }

    @Transactional
    public EducationDto addEducation(UUID userId, EducationDto dto) {
        CandidateProfile profile = getOwnedProfile(userId);
        CandidateEducation entity = new CandidateEducation();
        entity.setCandidateProfile(profile);
        entity.setInstitutionName(dto.institutionName().trim());
        entity.setDegree(dto.degree().trim());
        entity.setFieldOfStudy(dto.fieldOfStudy());
        entity.setStartYear(dto.startYear());
        entity.setEndYear(dto.endYear());
        entity.setGradeOrCgpa(dto.gradeOrCgpa());
        entity.setVerifiedByUser(true);

        CandidateEducation saved = educationRepository.save(entity);
        recalculateCompleteness(profile);
        profileRepository.save(profile);
        return toEducationDto(saved);
    }

    @Transactional
    public void deleteEducation(UUID userId, UUID educationId) {
        CandidateProfile profile = getOwnedProfile(userId);
        CandidateEducation entity = educationRepository.findByIdAndCandidateProfileId(educationId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education record not found"));
        educationRepository.delete(entity);
        recalculateCompleteness(profile);
        profileRepository.save(profile);
    }

    @Transactional
    public ExperienceDto addExperience(UUID userId, ExperienceDto dto) {
        CandidateProfile profile = getOwnedProfile(userId);
        CandidateExperience entity = new CandidateExperience();
        entity.setCandidateProfile(profile);
        entity.setCompanyName(dto.companyName().trim());
        entity.setJobTitle(dto.jobTitle().trim());
        entity.setLocation(dto.location());
        entity.setStartDate(dto.startDate());
        entity.setEndDate(dto.endDate());
        entity.setCurrent(dto.current());
        entity.setDescription(dto.description());
        entity.setVerifiedByUser(true);

        CandidateExperience saved = experienceRepository.save(entity);
        recalculateCompleteness(profile);
        profileRepository.save(profile);
        return toExperienceDto(saved);
    }

    @Transactional
    public void deleteExperience(UUID userId, UUID experienceId) {
        CandidateProfile profile = getOwnedProfile(userId);
        CandidateExperience entity = experienceRepository.findByIdAndCandidateProfileId(experienceId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Experience record not found"));
        experienceRepository.delete(entity);
        recalculateCompleteness(profile);
        profileRepository.save(profile);
    }

    @Transactional
    public SkillDto addSkill(UUID userId, SkillDto dto) {
        CandidateProfile profile = getOwnedProfile(userId);
        String cleanSkill = dto.skillName().trim();
        if (skillRepository.existsByCandidateProfileIdAndSkillNameIgnoreCase(profile.getId(), cleanSkill)) {
            throw new ConflictException("Skill already exists in profile: " + cleanSkill);
        }

        CandidateSkill entity = new CandidateSkill();
        entity.setCandidateProfile(profile);
        entity.setSkillName(cleanSkill);
        entity.setProficiencyLevel(dto.proficiencyLevel());
        entity.setYearsOfExperience(dto.yearsOfExperience());
        entity.setVerifiedByUser(true);

        CandidateSkill saved = skillRepository.save(entity);
        recalculateCompleteness(profile);
        profileRepository.save(profile);
        return toSkillDto(saved);
    }

    @Transactional
    public void deleteSkill(UUID userId, UUID skillId) {
        CandidateProfile profile = getOwnedProfile(userId);
        CandidateSkill entity = skillRepository.findByIdAndCandidateProfileId(skillId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill record not found"));
        skillRepository.delete(entity);
        recalculateCompleteness(profile);
        profileRepository.save(profile);
    }

    private CandidateProfile getOwnedProfile(UUID userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }

    private void recalculateCompleteness(CandidateProfile profile) {
        int score = 0;
        if (hasText(profile.getHeadline())) score += 15;
        if (hasText(profile.getBio())) score += 10;
        if (hasText(profile.getCurrentLocation())) score += 10;
        if (hasText(profile.getCareerStage())) score += 10;
        if (hasText(profile.getHighestEducationLevel())) score += 10;
        if (!educationRepository.findByCandidateProfileIdOrderByEndYearDesc(profile.getId()).isEmpty()) score += 15;
        if (!skillRepository.findByCandidateProfileIdOrderBySkillNameAsc(profile.getId()).isEmpty()) score += 15;
        CandidatePreference pref = preferenceRepository.findByCandidateProfileId(profile.getId()).orElse(null);
        if (pref != null && hasText(pref.getPreferredJobTitles())) score += 15;
        profile.setProfileCompletenessPercentage(Math.min(100, score));
    }

    private CandidateProfileResponse buildFullResponse(CandidateProfile profile) {
        CandidatePreference pref = preferenceRepository.findByCandidateProfileId(profile.getId()).orElse(null);
        List<EducationDto> educations = educationRepository.findByCandidateProfileIdOrderByEndYearDesc(profile.getId())
                .stream().map(this::toEducationDto).toList();
        List<ExperienceDto> experiences = experienceRepository.findByCandidateProfileIdOrderByStartDateDesc(profile.getId())
                .stream().map(this::toExperienceDto).toList();
        List<SkillDto> skills = skillRepository.findByCandidateProfileIdOrderBySkillNameAsc(profile.getId())
                .stream().map(this::toSkillDto).toList();

        return new CandidateProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getEmail(),
                profile.getUser().getFirstName(),
                profile.getUser().getLastName(),
                profile.getHeadline(),
                profile.getBio(),
                profile.getCurrentLocation(),
                profile.getCountryCode(),
                profile.getCareerStage(),
                profile.getTotalExperienceMonths(),
                profile.getHighestEducationLevel(),
                profile.getWorkAuthorizationStatus(),
                profile.getRequiresVisaSponsorship(),
                profile.getProfileCompletenessPercentage(),
                pref != null ? toPreferenceResponse(pref) : new CandidatePreferenceResponse(
                        List.of(), List.of(), List.of(), List.of(), null, "USD", false
                ),
                educations,
                experiences,
                skills,
                profile.getUpdatedAt()
        );
    }

    private CandidatePreferenceResponse toPreferenceResponse(CandidatePreference pref) {
        return new CandidatePreferenceResponse(
                splitCsv(pref.getPreferredJobTitles()),
                splitCsv(pref.getPreferredLocations()),
                splitCsv(pref.getPreferredWorkArrangements()),
                splitCsv(pref.getPreferredEmploymentTypes()),
                pref.getMinimumCompensation(),
                pref.getCompensationCurrency(),
                pref.isOpenToRelocation()
        );
    }

    private EducationDto toEducationDto(CandidateEducation e) {
        return new EducationDto(e.getId(), e.getInstitutionName(), e.getDegree(), e.getFieldOfStudy(),
                e.getStartYear(), e.getEndYear(), e.getGradeOrCgpa(), e.isVerifiedByUser());
    }

    private ExperienceDto toExperienceDto(CandidateExperience e) {
        return new ExperienceDto(e.getId(), e.getCompanyName(), e.getJobTitle(), e.getLocation(),
                e.getStartDate(), e.getEndDate(), e.isCurrent(), e.getDescription(), e.isVerifiedByUser());
    }

    private SkillDto toSkillDto(CandidateSkill s) {
        return new SkillDto(s.getId(), s.getSkillName(), s.getProficiencyLevel(),
                s.getYearsOfExperience(), s.isVerifiedByUser());
    }

    private String joinCsv(List<String> items) {
        if (items == null || items.isEmpty()) return "";
        return items.stream().map(String::trim).filter(s -> !s.isEmpty()).reduce((a, b) -> a + "," + b).orElse("");
    }

    private List<String> splitCsv(String raw) {
        if (!hasText(raw)) return Collections.emptyList();
        return Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
