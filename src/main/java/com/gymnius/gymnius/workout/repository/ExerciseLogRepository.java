package com.gymnius.gymnius.workout.repository;

import com.gymnius.gymnius.workout.model.ExerciseLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExerciseLogRepository extends JpaRepository<ExerciseLog, Long> {
    List<ExerciseLog> findByUserIdAndExerciseIdOrderByLoggedAtDesc(Long userId, Long exerciseId);
    List<ExerciseLog> findByUserIdAndRoutineExerciseIdOrderByLoggedAtDesc(Long userId, Long routineExerciseId);
}