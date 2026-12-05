package com.nexjob.candidate.controller;

import com.nexjob.auth.security.AuthenticatedUser;
import com.nexjob.candidate.dto.*;
import com.nexjob.candidate.service.CandidateProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/candidate")
public class CandidateController {

    private final CandidateProfileService profileService;

    public CandidateController(CandidateProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public ResponseEntity<CandidateProfileResponse> getProfile(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(profileService.getProfile(currentUser.getId()));
    }

    @PutMapping("/profile")
    public ResponseEntity<CandidateProfileResponse> updateProfile(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(currentUser.getId(), request));
    }

    @GetMapping("/preferences")
    public ResponseEntity<CandidatePreferenceResponse> getPreferences(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(profileService.getPreferences(currentUser.getId()));
    }

    @PutMapping("/preferences")
    public ResponseEntity<CandidatePreferenceResponse> updatePreferences(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody UpdatePreferenceRequest request) {
        return ResponseEntity.ok(profileService.updatePreferences(currentUser.getId(), request));
    }

    @PostMapping("/educations")
    public ResponseEntity<EducationDto> addEducation(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody EducationDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.addEducation(currentUser.getId(), request));
    }

    @DeleteMapping("/educations/{educationId}")
    public ResponseEntity<Void> deleteEducation(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PathVariable UUID educationId) {
        profileService.deleteEducation(currentUser.getId(), educationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/experiences")
    public ResponseEntity<ExperienceDto> addExperience(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody ExperienceDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.addExperience(currentUser.getId(), request));
    }

    @DeleteMapping("/experiences/{experienceId}")
    public ResponseEntity<Void> deleteExperience(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PathVariable UUID experienceId) {
        profileService.deleteExperience(currentUser.getId(), experienceId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/skills")
    public ResponseEntity<SkillDto> addSkill(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody SkillDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.addSkill(currentUser.getId(), request));
    }

    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<Void> deleteSkill(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PathVariable UUID skillId) {
        profileService.deleteSkill(currentUser.getId(), skillId);
        return ResponseEntity.noContent().build();
    }
}
