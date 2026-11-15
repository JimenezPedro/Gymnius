package com.gymnius.gymnius.workout.dto;

import com.gymnius.gymnius.workout.model.MuscleGroup;

public record ExerciseResponse(Long id, String name, MuscleGroup muscleGroup, String description, boolean isCustom) {}