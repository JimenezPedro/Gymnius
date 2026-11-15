package com.gymnius.gymnius.workout.repository;

// ExerciseRepository.java
import com.gymnius.gymnius.workout.model.Exercise;
import com.gymnius.gymnius.workout.model.MuscleGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    @Query("SELECT e FROM Exercise e WHERE e.createdBy IS NULL OR e.createdBy.id = :userId ORDER BY e.name ASC")
    List<Exercise> findAvailableForUser(Long userId);

    List<Exercise> findByMuscleGroup(MuscleGroup muscleGroup);
}