package com.gymnius.gymnius.user.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Past;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateProfileRequest(
        @DecimalMin("50.0") @DecimalMax("250.0") BigDecimal heightCm,
        @DecimalMin("20.0") @DecimalMax("350.0") BigDecimal weightKg,
        @DecimalMin("1.0") @DecimalMax("70.0") BigDecimal bodyFatPercentage,
        @DecimalMin("30.0") @DecimalMax("200.0") BigDecimal chestCm,
        @DecimalMin("30.0") @DecimalMax("200.0") BigDecimal waistCm,
        @DecimalMin("30.0") @DecimalMax("200.0") BigDecimal hipsCm,
        @DecimalMin("10.0") @DecimalMax("80.0") BigDecimal bicepsCm,
        @DecimalMin("20.0") @DecimalMax("120.0") BigDecimal thighCm,
        @Past LocalDate birthDate,
        String gender,
        String avatarUrl
) {}
