package com.gymnius.gymnius.workout.service;

import com.gymnius.gymnius.user.model.Role;
import com.gymnius.gymnius.user.model.User;
import com.gymnius.gymnius.user.repository.UserRepository;
import com.gymnius.gymnius.user.service.TrainerService;
import com.gymnius.gymnius.workout.dto.*;
import com.gymnius.gymnius.workout.model.*;
import com.gymnius.gymnius.workout.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final ExerciseRepository exerciseRepository;
    private final RoutineRepository routineRepository;
    private final RoutineExerciseRepository routineExerciseRepository;
    private final ExerciseLogRepository exerciseLogRepository;
    private final RoutineCommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TrainerService trainerService;

    // --- 1. CATÁLOGO DE EJERCICIOS ---
    @Transactional(readOnly = true)
    public List<ExerciseResponse> getAvailableExercises(User user) {
        return exerciseRepository.findAvailableForUser(user.getId()).stream()
                .map(e -> new ExerciseResponse(e.getId(), e.getName(), e.getMuscleGroup(), e.getDescription(), e.getImageUrl(), e.getCreatedBy() != null))
                .toList();
    }

    @Transactional
    public ExerciseResponse createCustomExercise(User user, CreateExerciseRequest req) {
        Exercise exercise = Exercise.builder()
                .name(req.name())
                .muscleGroup(req.muscleGroup())
                .description(req.description())
                .createdBy(user)
                .build();
        Exercise saved = exerciseRepository.save(exercise);
        return new ExerciseResponse(saved.getId(), saved.getName(), saved.getMuscleGroup(), saved.getDescription(), saved.getImageUrl(), true);
    }

    // --- 2. RUTINAS (PROPIAS Y ASIGNADAS POR ENTRENADOR) ---
    @Transactional
    public RoutineResponse createRoutine(User actor, Long targetUserId, SaveRoutineRequest req) {
        User owner = resolveRoutineOwner(actor, targetUserId);

        Routine routine = Routine.builder()
                .user(owner)
                .createdBy(actor)
                .name(req.name())
                .description(req.description())
                .isActive(req.isActive() != null ? req.isActive() : true)
                .build();

        if (req.exercises() != null) {
            int idx = 1;
            for (RoutineExerciseItemRequest item : req.exercises()) {
                Exercise ex = exerciseRepository.findById(item.exerciseId())
                        .orElseThrow(() -> new IllegalArgumentException("Ejercicio no encontrado: " + item.exerciseId()));
                routine.getExercises().add(RoutineExercise.builder()
                        .routine(routine)
                        .exercise(ex)
                        .dayLabel(item.dayLabel())
                        .orderIndex(item.orderIndex() != null ? item.orderIndex() : idx++)
                        .targetSets(item.targetSets())
                        .targetReps(item.targetReps())
                        .restSeconds(item.restSeconds() != null ? item.restSeconds() : 90)
                        .notes(item.notes())
                        .build());
            }
        }

        return mapRoutineToResponse(routineRepository.save(routine));
    }

    @Transactional(readOnly = true)
    public List<RoutineResponse> getRoutinesForUser(User actor, Long targetUserId) {
        User owner = resolveRoutineOwner(actor, targetUserId);
        return routineRepository.findByUserIdOrderByCreatedAtDesc(owner.getId()).stream()
                .map(this::mapRoutineToResponse)
                .toList();
    }

    @Transactional
    public RoutineResponse updateRoutine(User actor, Long routineId, SaveRoutineRequest req) {
        Routine routine = getRoutineWithWriteAccess(actor, routineId);
        routine.setName(req.name());
        routine.setDescription(req.description());
        if (req.isActive() != null) routine.setIsActive(req.isActive());

        if (req.exercises() != null) {
            routine.getExercises().clear();
            int idx = 1;
            for (RoutineExerciseItemRequest item : req.exercises()) {
                Exercise ex = exerciseRepository.findById(item.exerciseId())
                        .orElseThrow(() -> new IllegalArgumentException("Ejercicio no encontrado: " + item.exerciseId()));
                routine.getExercises().add(RoutineExercise.builder()
                        .routine(routine)
                        .exercise(ex)
                        .dayLabel(item.dayLabel())
                        .orderIndex(item.orderIndex() != null ? item.orderIndex() : idx++)
                        .targetSets(item.targetSets())
                        .targetReps(item.targetReps())
                        .restSeconds(item.restSeconds() != null ? item.restSeconds() : 90)
                        .notes(item.notes())
                        .build());
            }
        }

        return mapRoutineToResponse(routineRepository.save(routine));
    }

    @Transactional
    public void deleteRoutine(User actor, Long routineId) {
        Routine routine = getRoutineWithWriteAccess(actor, routineId);
        routineRepository.delete(routine);
    }

    // --- 3. COMENTARIOS EN RUTINAS ---
    @Transactional
    public RoutineCommentResponse addComment(User actor, Long routineId, String commentText) {
        Routine routine = getRoutineWithWriteAccess(actor, routineId);
        RoutineComment comment = RoutineComment.builder()
                .routine(routine)
                .author(actor)
                .comment(commentText)
                .build();
        RoutineComment saved = commentRepository.save(comment);
        return new RoutineCommentResponse(
                saved.getId(),
                actor.getDisplayUsername(),
                actor.getRole().name(),
                saved.getComment(),
                saved.getCreatedAt()
        );
    }

    // --- 4. REGISTRO Y ACTUALIZACIÓN DE MARCAS ---
    @Transactional
    public ExerciseLogResponse logSet(User athlete, LogExerciseSetRequest req) {
        Exercise exercise = exerciseRepository.findById(req.exerciseId())
                .orElseThrow(() -> new IllegalArgumentException("Ejercicio no encontrado"));

        RoutineExercise routineExercise = null;
        if (req.routineExerciseId() != null) {
            routineExercise = routineExerciseRepository.findById(req.routineExerciseId())
                    .orElseThrow(() -> new IllegalArgumentException("Ejercicio de rutina no encontrado"));
        }

        ExerciseLog log = ExerciseLog.builder()
                .user(athlete)
                .exercise(exercise)
                .routineExercise(routineExercise)
                .setNumber(req.setNumber() != null ? req.setNumber() : 1)
                .weightKg(req.weightKg())
                .reps(req.reps())
                .rpe(req.rpe())
                .notes(req.notes())
                .build();

        return mapLogToResponse(exerciseLogRepository.save(log));
    }

    @Transactional
    public ExerciseLogResponse updateLog(User athlete, Long logId, LogExerciseSetRequest req) {
        ExerciseLog log = exerciseLogRepository.findById(logId)
                .orElseThrow(() -> new IllegalArgumentException("Registro de marca no encontrado"));
        if (!log.getUser().getId().equals(athlete.getId())) {
            throw new AccessDeniedException("No puedes modificar marcas de otro usuario");
        }
        if (req.setNumber() != null) log.setSetNumber(req.setNumber());
        log.setWeightKg(req.weightKg());
        log.setReps(req.reps());
        log.setRpe(req.rpe());
        log.setNotes(req.notes());
        return mapLogToResponse(exerciseLogRepository.save(log));
    }

    @Transactional(readOnly = true)
    public List<ExerciseLogResponse> getExerciseHistory(User actor, Long targetUserId, Long exerciseId) {
        User owner = resolveRoutineOwner(actor, targetUserId);
        return exerciseLogRepository.findByUserIdAndExerciseIdOrderByLoggedAtDesc(owner.getId(), exerciseId).stream()
                .map(this::mapLogToResponse)
                .toList();
    }

    // --- HELPERS DE SEGURIDAD Y MAPEO ---
    private User resolveRoutineOwner(User actor, Long targetUserId) {
        if (targetUserId == null || targetUserId.equals(actor.getId())) {
            return actor;
        }
        if (actor.getRole() != Role.TRAINER) {
            throw new AccessDeniedException("No tienes permiso para gestionar rutinas de otro usuario");
        }
        trainerService.validateTrainerAccessToClient(actor.getId(), targetUserId);
        return userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Asesorado no encontrado"));
    }

    private Routine getRoutineWithWriteAccess(User actor, Long routineId) {
        Routine routine = routineRepository.findById(routineId)
                .orElseThrow(() -> new IllegalArgumentException("Rutina no encontrada"));
        Long ownerId = routine.getUser().getId();
        if (ownerId.equals(actor.getId())) {
            return routine;
        }
        if (actor.getRole() == Role.TRAINER) {
            trainerService.validateTrainerAccessToClient(actor.getId(), ownerId);
            return routine;
        }
        throw new AccessDeniedException("No tienes permiso sobre esta rutina");
    }

    private RoutineResponse mapRoutineToResponse(Routine r) {
        List<RoutineExerciseResponse> exercises = r.getExercises().stream()
                .map(re -> new RoutineExerciseResponse(
                        re.getId(),
                        re.getExercise().getId(),
                        re.getExercise().getName(),
                        re.getExercise().getMuscleGroup(),
                        re.getExercise().getImageUrl(),
                        re.getDayLabel(),
                        re.getOrderIndex(),
                        re.getTargetSets(),
                        re.getTargetReps(),
                        re.getRestSeconds(),
                        re.getNotes()
                )).toList();

        List<RoutineCommentResponse> comments = r.getComments().stream()
                .map(c -> new RoutineCommentResponse(
                        c.getId(),
                        c.getAuthor().getDisplayUsername(),
                        c.getAuthor().getRole().name(),
                        c.getComment(),
                        c.getCreatedAt()
                )).toList();

        return new RoutineResponse(
                r.getId(),
                r.getUser().getId(),
                r.getUser().getDisplayUsername(),
                r.getCreatedBy().getDisplayUsername(),
                r.getName(),
                r.getDescription(),
                r.getIsActive(),
                exercises,
                comments,
                r.getCreatedAt()
        );
    }

    private ExerciseLogResponse mapLogToResponse(ExerciseLog l) {
        return new ExerciseLogResponse(
                l.getId(),
                l.getExercise().getId(),
                l.getExercise().getName(),
                l.getRoutineExercise() != null ? l.getRoutineExercise().getId() : null,
                l.getSetNumber(),
                l.getWeightKg(),
                l.getReps(),
                l.getRpe(),
                l.getNotes(),
                l.getLoggedAt()
        );
    }
}