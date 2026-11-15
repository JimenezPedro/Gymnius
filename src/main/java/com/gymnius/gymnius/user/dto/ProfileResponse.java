package com.gymnius.gymnius.user.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ProfileResponse(
        Long userId,
        String username,
        String email,
        BigDecimal heightCm,
        BigDecimal weightKg,
        BigDecimal bodyFatPercentage,
        BigDecimal chestCm,
        BigDecimal waistCm,
        BigDecimal hipsCm,
        BigDecimal bicepsCm,
        BigDecimal thighCm,
        LocalDate birthDate,
        String gender,
        String avatarUrl,
        BigDecimal bmi,
        Integer bmrKcal,
        OffsetDateTime updatedAt
) {}
