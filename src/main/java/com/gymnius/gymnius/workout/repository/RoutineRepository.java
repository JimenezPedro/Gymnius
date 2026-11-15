package com.gymnius.gymnius.workout.repository;

// RoutineRepository.java
import com.gymnius.gymnius.workout.model.Routine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoutineRepository extends JpaRepository<Routine, Long> {
    List<Routine> findByUserIdOrderByCreatedAtDesc(Long userId);
}