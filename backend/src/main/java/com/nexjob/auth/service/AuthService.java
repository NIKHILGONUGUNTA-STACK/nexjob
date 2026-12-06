package com.nexjob.auth.service;

import com.nexjob.auth.dto.*;
import com.nexjob.auth.entity.RefreshToken;
import com.nexjob.auth.entity.Role;
import com.nexjob.auth.entity.User;
import com.nexjob.auth.repository.RefreshTokenRepository;
import com.nexjob.auth.repository.RoleRepository;
import com.nexjob.auth.repository.UserRepository;
import com.nexjob.auth.security.GoogleTokenVerifierService;
import com.nexjob.auth.security.JwtService;
import com.nexjob.candidate.entity.CandidatePreference;
import com.nexjob.candidate.entity.CandidateProfile;
import com.nexjob.candidate.repository.CandidatePreferenceRepository;
import com.nexjob.candidate.repository.CandidateProfileRepository;
import com.nexjob.common.exception.ConflictException;
import com.nexjob.common.exception.ResourceNotFoundException;
import com.nexjob.common.exception.UnauthorizedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidatePreferenceRepository candidatePreferenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GoogleTokenVerifierService googleTokenVerifier;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            CandidateProfileRepository candidateProfileRepository,
            CandidatePreferenceRepository candidatePreferenceRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            GoogleTokenVerifierService googleTokenVerifier,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.candidatePreferenceRepository = candidatePreferenceRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.googleTokenVerifier = googleTokenVerifier;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        Role candidateRole = roleRepository.findByName("ROLE_CANDIDATE")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_CANDIDATE")));

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setRoles(Set.of(candidateRole));
        User savedUser = userRepository.save(user);

        // Initialize empty candidate profile and preferences for tenant isolation
        CandidateProfile profile = new CandidateProfile();
        profile.setUser(savedUser);
        CandidateProfile savedProfile = candidateProfileRepository.save(profile);

        CandidatePreference preference = new CandidatePreference();
        preference.setCandidateProfile(savedProfile);
        candidatePreferenceRepository.save(preference);

        return issueTokens(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User existing = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (existing.getPasswordHash() == null) {
            throw new UnauthorizedException("This account uses Google Sign-In. Please continue with Google.");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        return issueTokens(existing);
    }

    @Transactional
    public AuthResponse authenticateWithGoogle(GoogleAuthRequest request) {
        GoogleTokenVerifierService.GoogleUserPayload googleUser = googleTokenVerifier.verifyIdToken(request.idToken());

        User user = userRepository.findByEmailIgnoreCase(googleUser.email())
                .orElseGet(() -> {
                    Role candidateRole = roleRepository.findByName("ROLE_CANDIDATE")
                            .orElseGet(() -> roleRepository.save(new Role("ROLE_CANDIDATE")));

                    User newUser = new User();
                    newUser.setEmail(googleUser.email());
                    newUser.setFirstName(googleUser.firstName());
                    newUser.setLastName(googleUser.lastName());
                    newUser.setAuthProvider("GOOGLE");
                    newUser.setProviderSubjectId(googleUser.subjectId());
                    newUser.setEmailVerified(true);
                    newUser.setRoles(Set.of(candidateRole));
                    User saved = userRepository.save(newUser);

                    CandidateProfile profile = new CandidateProfile();
                    profile.setUser(saved);
                    CandidateProfile savedProfile = candidateProfileRepository.save(profile);

                    CandidatePreference preference = new CandidatePreference();
                    preference.setCandidateProfile(savedProfile);
                    candidatePreferenceRepository.save(preference);

                    return saved;
                });

        if (user.getProviderSubjectId() == null) {
            user.setProviderSubjectId(googleUser.subjectId());
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenHash = jwtService.hashToken(request.refreshToken());
        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        User user = existingToken.getUser();

        // Reuse detection: if a revoked token is presented, revoke all active tokens for this user
        if (existingToken.isRevoked()) {
            refreshTokenRepository.revokeAllActiveTokensForUser(user.getId());
            throw new UnauthorizedException("Refresh token reuse detected. Please log in again.");
        }

        if (existingToken.getExpiresAt().isBefore(Instant.now())) {
            existingToken.setRevoked(true);
            refreshTokenRepository.save(existingToken);
            throw new UnauthorizedException("Refresh token expired");
        }

        // Rotate: revoke current token and link to newly issued replacement
        String newRawRefresh = jwtService.generateOpaqueRefreshToken();
        String newRefreshHash = jwtService.hashToken(newRawRefresh);

        existingToken.setRevoked(true);
        existingToken.setReplacedByTokenHash(newRefreshHash);
        refreshTokenRepository.save(existingToken);

        RefreshToken replacement = new RefreshToken();
        replacement.setUser(user);
        replacement.setTokenHash(newRefreshHash);
        replacement.setExpiresAt(jwtService.getRefreshTokenExpiry());
        refreshTokenRepository.save(replacement);

        return buildAuthResponse(user, newRawRefresh);
    }

    @Transactional
    public void logout(UUID userId, String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            String hash = jwtService.hashToken(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
                if (token.getUser().getId().equals(userId)) {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                }
            });
        } else {
            refreshTokenRepository.revokeAllActiveTokensForUser(userId);
        }
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toUserSummary(user);
    }

    private AuthResponse issueTokens(User user) {
        String rawRefresh = jwtService.generateOpaqueRefreshToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(jwtService.hashToken(rawRefresh));
        refreshToken.setExpiresAt(jwtService.getRefreshTokenExpiry());
        refreshTokenRepository.save(refreshToken);

        return buildAuthResponse(user, rawRefresh);
    }

    private AuthResponse buildAuthResponse(User user, String rawRefresh) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), roleNames);
        return new AuthResponse(
                accessToken,
                rawRefresh,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                toUserSummary(user)
        );
    }

    private UserSummaryResponse toUserSummary(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                roleNames
        );
    }
}
