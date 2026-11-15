package com.gymnius.gymnius.workout.dto;

import java.time.OffsetDateTime;

public record RoutineCommentResponse(Long id, String authorUsername, String authorRole, String comment, OffsetDateTime createdAt) {}