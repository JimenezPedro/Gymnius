package com.gymnius.gymnius.workout.dto;


import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ExerciseLogResponse(
        Long id,
        Long exerciseId,
        String exerciseName,
        Long routineExerciseId,
        Integer setNumber,
        BigDecimal weightKg,
        Integer reps,
        BigDecimal rpe,
        String notes,
        OffsetDateTime loggedAt
) {}