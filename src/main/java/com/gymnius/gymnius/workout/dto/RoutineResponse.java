package com.gymnius.gymnius.workout.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record RoutineResponse(
        Long id,
        Long ownerId,
        String ownerUsername,
        String createdByUsername,
        String name,
        String description,
        Boolean isActive,
        List<RoutineExerciseResponse> exercises,
        List<RoutineCommentResponse> comments,
        OffsetDateTime createdAt
) {}