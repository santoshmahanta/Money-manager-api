package com.santosh.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.santosh.dto.AuthDTO;
import com.santosh.dto.ProfileDTO;
import com.santosh.entity.ProfileEntity;
import com.santosh.repository.ProfileRepository;
import com.santosh.utill.JWTUtil;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;

    public ProfileService(ProfileRepository profileRepository,
                          EmailService emailService,
                          PasswordEncoder passwordEncoder,
                          AuthenticationManager authenticationManager,
                          JWTUtil jwtUtil) {
        this.profileRepository = profileRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }
    @Value("${app.activation.URL:http://localhost:8080/activate}")
private String activationURL;
    public ProfileDTO registerProfile(ProfileDTO profileDTO) {
        ProfileEntity entity = toEntity(profileDTO);
        entity.setActivationToken(UUID.randomUUID().toString());
        entity.setActive(false);

        ProfileEntity newProfile = profileRepository.save(entity);

        String activationLink =activationURL+"/api/profiles/activate?activationToken=" + newProfile.getActivationToken();
        String subject = "Activate your Money Manager account";
        String body = "Click on the following link to activate your account: " + activationLink;

        emailService.sendEmail(newProfile.getEmail(), subject, body);

        return toDTO(newProfile);
    }

    public ProfileEntity toEntity(ProfileDTO dto) {
        if (dto == null) return null;

        ProfileEntity entity = new ProfileEntity();
        entity.setId(dto.getId());
        entity.setFullName(dto.getFullName());
        entity.setEmail(dto.getEmail());
        entity.setPassword(passwordEncoder.encode(dto.getPassword()));
        entity.setProfileImageUrl(dto.getProfileImageUrl());
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setUpdatedAt(dto.getUpdatedAt());
        entity.setActive(dto.isActive());
        entity.setActivationToken(dto.getActivationToken());
        return entity;
    }

    public ProfileDTO toDTO(ProfileEntity entity) {
        if (entity == null) return null;

        ProfileDTO dto = new ProfileDTO();
        dto.setId(entity.getId());
        dto.setFullName(entity.getFullName());
        dto.setEmail(entity.getEmail());
        dto.setPassword(null);
        dto.setProfileImageUrl(entity.getProfileImageUrl());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setActive(entity.isActive());
        dto.setActivationToken(entity.getActivationToken());
        return dto;
    }

    public boolean activateProfile(String activationToken) {
        return profileRepository.findByActivationToken(activationToken)
                .map(profile -> {
                    profile.setActive(true);
                    profileRepository.save(profile);
                    return true;
                })
                .orElse(false);
    }

    public boolean isAccountActive(String email) {
        return profileRepository.findByEmail(email)
                .map(ProfileEntity::isActive)
                .orElse(false);
    }

    public ProfileEntity getCurrentProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return profileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: " + email));
    }

    public ProfileDTO getPublicProfile(String email) {
        ProfileEntity currentUser;
        if (email == null || email.isEmpty()) {
            currentUser = getCurrentProfile();
        } else {
            currentUser = profileRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: " + email));
        }

        ProfileDTO dto = new ProfileDTO();
        dto.setId(currentUser.getId());
        dto.setFullName(currentUser.getFullName());
        dto.setEmail(currentUser.getEmail());
        dto.setProfileImageUrl(currentUser.getProfileImageUrl());
        dto.setCreatedAt(currentUser.getCreatedAt());
        dto.setUpdatedAt(currentUser.getUpdatedAt());
        return dto;
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword())
            );

            String jwtToken = jwtUtil.generateToken(authDTO.getEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("token", jwtToken);
            response.put("user", getPublicProfile(authDTO.getEmail()));
            return response;

        } catch (Exception e) {
            throw new RuntimeException("Invalid email or password");
        }
    }
}
