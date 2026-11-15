package com.gymnius.gymnius.workout.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record LogExerciseSetRequest(
        @NotNull Long exerciseId,
        Long routineExerciseId,
        @Min(1) Integer setNumber,
        @NotNull @DecimalMin("0.0") BigDecimal weightKg,
        @NotNull @Min(1) Integer reps,
        BigDecimal rpe,
        String notes
) {}