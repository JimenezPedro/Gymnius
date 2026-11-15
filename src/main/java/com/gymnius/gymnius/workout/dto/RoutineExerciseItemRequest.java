package com.gymnius.gymnius.workout.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoutineExerciseItemRequest(
        @NotNull Long exerciseId,
        String dayLabel,
        @Min(1) Integer orderIndex,
        @NotNull @Min(1) Integer targetSets,
        @NotBlank String targetReps,
        Integer restSeconds,
        String notes
) {}