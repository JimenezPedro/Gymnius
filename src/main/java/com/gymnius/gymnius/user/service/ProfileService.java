package com.gymnius.gymnius.user.service;

import com.gymnius.gymnius.user.dto.ProfileResponse;
import com.gymnius.gymnius.user.dto.UpdateProfileRequest;
import com.gymnius.gymnius.user.model.User;
import com.gymnius.gymnius.user.model.UserProfile;
import com.gymnius.gymnius.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public ProfileResponse getProfileByUserId(Long userId) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Perfil no encontrado para el usuario"));
        return mapToResponse(profile);
    }

    @Transactional
    public ProfileResponse updateMyProfile(User currentUser, UpdateProfileRequest req) {
        UserProfile profile = profileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> UserProfile.builder().user(currentUser).build());

        if (req.heightCm() != null) profile.setHeightCm(req.heightCm());
        if (req.weightKg() != null) profile.setWeightKg(req.weightKg());
        if (req.bodyFatPercentage() != null) profile.setBodyFatPercentage(req.bodyFatPercentage());
        if (req.chestCm() != null) profile.setChestCm(req.chestCm());
        if (req.waistCm() != null) profile.setWaistCm(req.waistCm());
        if (req.hipsCm() != null) profile.setHipsCm(req.hipsCm());
        if (req.bicepsCm() != null) profile.setBicepsCm(req.bicepsCm());
        if (req.thighCm() != null) profile.setThighCm(req.thighCm());
        if (req.birthDate() != null) profile.setBirthDate(req.birthDate());
        if (req.gender() != null) profile.setGender(req.gender());
        if (req.avatarUrl() != null) profile.setAvatarUrl(req.avatarUrl());

        UserProfile saved = profileRepository.save(profile);
        return mapToResponse(saved);
    }

    private ProfileResponse mapToResponse(UserProfile p) {
        User user = p.getUser();
        BigDecimal bmi = calculateBmi(p.getWeightKg(), p.getHeightCm());
        Integer bmr = calculateBmr(p.getWeightKg(), p.getHeightCm(), p.getBirthDate(), p.getGender());

        return new ProfileResponse(
                user.getId(),
                user.getDisplayUsername(),
                user.getEmail(),
                p.getHeightCm(),
                p.getWeightKg(),
                p.getBodyFatPercentage(),
                p.getChestCm(),
                p.getWaistCm(),
                p.getHipsCm(),
                p.getBicepsCm(),
                p.getThighCm(),
                p.getBirthDate(),
                p.getGender(),
                p.getAvatarUrl(),
                bmi,
                bmr,
                p.getUpdatedAt()
        );
    }

    private BigDecimal calculateBmi(BigDecimal weightKg, BigDecimal heightCm) {
        if (weightKg == null || heightCm == null || heightCm.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal heightM = heightCm.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal heightSquared = heightM.multiply(heightM);
        return weightKg.divide(heightSquared, 2, RoundingMode.HALF_UP);
    }

    private Integer calculateBmr(BigDecimal weightKg, BigDecimal heightCm, LocalDate birthDate, String gender) {
        if (weightKg == null || heightCm == null || birthDate == null || gender == null) {
            return null;
        }
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        double base = (10.0 * weightKg.doubleValue()) + (6.25 * heightCm.doubleValue()) - (5.0 * age);
        double offset = gender.equalsIgnoreCase("FEMALE") || gender.equalsIgnoreCase("MUJER") ? -161.0 : 5.0;
        return (int) Math.round(base + offset);
    }
}