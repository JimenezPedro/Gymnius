package com.gymnius.gymnius.workout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record SaveRoutineRequest(
        @NotBlank String name,
        String description,
        Boolean isActive,
        @Valid List<RoutineExerciseItemRequest> exercises
) {}