package com.gymnius.gymnius.workout.dto;

import jakarta.validation.constraints.NotBlank;

public record AddCommentRequest(@NotBlank String comment) {}