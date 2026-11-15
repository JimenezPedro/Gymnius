package com.gymnius.gymnius.workout.dto;

import com.gymnius.gymnius.workout.model.MuscleGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateExerciseRequest(
        @NotBlank String name,
        @NotNull MuscleGroup muscleGroup,
        String description
) {}