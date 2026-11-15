package com.gymnius.gymnius.workout.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "routine_exercises")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoutineExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "routine_id", nullable = false)
    private Routine routine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Column(name = "day_label", length = 50)
    private String dayLabel;

    @Column(name = "order_index", nullable = false)
    @Builder.Default
    private Integer orderIndex = 1;

    @Column(name = "target_sets", nullable = false)
    @Builder.Default
    private Integer targetSets = 3;

    @Column(name = "target_reps", nullable = false, length = 30)
    @Builder.Default
    private String targetReps = "8-12";

    @Column(name = "rest_seconds")
    @Builder.Default
    private Integer restSeconds = 90;

    @Column(columnDefinition = "TEXT")
    private String notes;
}