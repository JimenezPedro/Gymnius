package com.gymnius.gymnius.workout.controller;

import com.gymnius.gymnius.user.model.User;
import com.gymnius.gymnius.workout.dto.*;
import com.gymnius.gymnius.workout.service.WorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    // --- CATÁLOGO ---
    @GetMapping("/exercises")
    public ResponseEntity<List<ExerciseResponse>> getExercises(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(workoutService.getAvailableExercises(user));
    }

    @PostMapping("/exercises")
    public ResponseEntity<ExerciseResponse> createExercise(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateExerciseRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.createCustomExercise(user, request));
    }

    // --- RUTINAS (Si se pasa ?clientId=X, el entrenador actúa sobre su asesorado) ---
    @PostMapping("/routines")
    public ResponseEntity<RoutineResponse> createRoutine(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long clientId,
            @Valid @RequestBody SaveRoutineRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.createRoutine(user, clientId, request));
    }

    @GetMapping("/routines")
    public ResponseEntity<List<RoutineResponse>> getRoutines(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long clientId
    ) {
        return ResponseEntity.ok(workoutService.getRoutinesForUser(user, clientId));
    }

    @PutMapping("/routines/{routineId}")
    public ResponseEntity<RoutineResponse> updateRoutine(
            @AuthenticationPrincipal User user,
            @PathVariable Long routineId,
            @Valid @RequestBody SaveRoutineRequest request
    ) {
        return ResponseEntity.ok(workoutService.updateRoutine(user, routineId, request));
    }

    @DeleteMapping("/routines/{routineId}")
    public ResponseEntity<Void> deleteRoutine(
            @AuthenticationPrincipal User user,
            @PathVariable Long routineId
    ) {
        workoutService.deleteRoutine(user, routineId);
        return ResponseEntity.noContent().build();
    }

    // --- COMENTARIOS EN RUTINA ---
    @PostMapping("/routines/{routineId}/comments")
    public ResponseEntity<RoutineCommentResponse> addComment(
            @AuthenticationPrincipal User user,
            @PathVariable Long routineId,
            @Valid @RequestBody AddCommentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.addComment(user, routineId, request.comment()));
    }

    // --- MARCAS / SERIES ---
    @PostMapping("/logs")
    public ResponseEntity<ExerciseLogResponse> logSet(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody LogExerciseSetRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.logSet(user, request));
    }

    @PutMapping("/logs/{logId}")
    public ResponseEntity<ExerciseLogResponse> updateLog(
            @AuthenticationPrincipal User user,
            @PathVariable Long logId,
            @Valid @RequestBody LogExerciseSetRequest request
    ) {
        return ResponseEntity.ok(workoutService.updateLog(user, logId, request));
    }

    @GetMapping("/logs/exercise/{exerciseId}")
    public ResponseEntity<List<ExerciseLogResponse>> getExerciseHistory(
            @AuthenticationPrincipal User user,
            @PathVariable Long exerciseId,
            @RequestParam(required = false) Long clientId
    ) {
        return ResponseEntity.ok(workoutService.getExerciseHistory(user, clientId, exerciseId));
    }
}