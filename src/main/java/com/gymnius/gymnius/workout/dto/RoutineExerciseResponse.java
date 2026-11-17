package com.gymnius.gymnius.workout.dto;

import com.gymnius.gymnius.workout.model.MuscleGroup;

public record RoutineExerciseResponse(
        Long id,
        Long exerciseId,
        String exerciseName,
        MuscleGroup muscleGroup,
        String imageUrl,
        String dayLabel,
        Integer orderIndex,
        Integer targetSets,
        String targetReps,
        Integer restSeconds,
        String notes
) {}