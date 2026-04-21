package com.gymconnect.controller;

import com.gymconnect.config.SecurityConfig.UserPrincipal;
import com.gymconnect.dto.request.*;
import com.gymconnect.dto.response.ExerciseDTO;
import com.gymconnect.dto.response.ProgramDTO;
import com.gymconnect.model.Exercise;
import com.gymconnect.model.User;
import com.gymconnect.repository.ExerciseRepository;
import com.gymconnect.repository.UserRepository;
import com.gymconnect.service.ProgramService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminProgramController {

    private final ProgramService programService;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;

    public AdminProgramController(ProgramService programService, ExerciseRepository exerciseRepository, UserRepository userRepository) {
        this.programService = programService;
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<com.gymconnect.dto.response.DashboardDTO> getDashboard() {
        return ResponseEntity.ok(programService.getAllPrograms().isEmpty() ?
            com.gymconnect.dto.response.DashboardDTO.builder()
                .totalMembers(0L)
                .monthlyRevenue(java.math.BigDecimal.ZERO)
                .expiringThisWeek(0L)
                .build() :
            programService.getAllPrograms().stream().findFirst().isPresent() ?
            com.gymconnect.dto.response.DashboardDTO.builder()
                .totalMembers((long) userRepository.findByRole(User.Role.MEMBER).size())
                .monthlyRevenue(java.math.BigDecimal.ZERO)
                .expiringThisWeek(0L)
                .build() : null);
    }

    @GetMapping("/exercises")
    public ResponseEntity<List<ExerciseDTO>> getAllExercises() {
        return ResponseEntity.ok(exerciseRepository.findAll().stream()
                .map(e -> ExerciseDTO.builder()
                        .id(e.getId())
                        .name(e.getName())
                        .description(e.getDescription())
                        .muscleGroup(e.getMuscleGroup())
                        .videoUrl(e.getVideoUrl())
                        .createdBy(e.getCreatedBy() != null ? e.getCreatedBy().getId() : null)
                        .build())
                .collect(Collectors.toList()));
    }

    @PostMapping("/exercises")
    public ResponseEntity<ExerciseDTO> createExercise(@Valid @RequestBody ExerciseRequest request, Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User creator = userRepository.findById(principal.userId()).orElse(null);

        Exercise exercise = Exercise.builder()
                .name(request.getName())
                .description(request.getDescription())
                .muscleGroup(request.getMuscleGroup())
                .videoUrl(request.getVideoUrl())
                .createdBy(creator)
                .build();

        exercise = exerciseRepository.save(exercise);
        return ResponseEntity.ok(ExerciseDTO.builder()
                .id(exercise.getId())
                .name(exercise.getName())
                .description(exercise.getDescription())
                .muscleGroup(exercise.getMuscleGroup())
                .videoUrl(exercise.getVideoUrl())
                .createdBy(creator != null ? creator.getId() : null)
                .build());
    }

    @PutMapping("/exercises/{id}")
    public ResponseEntity<ExerciseDTO> updateExercise(@PathVariable Long id, @Valid @RequestBody ExerciseRequest request) {
        Exercise exercise = exerciseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exercise not found"));

        exercise.setName(request.getName());
        exercise.setDescription(request.getDescription());
        exercise.setMuscleGroup(request.getMuscleGroup());
        exercise.setVideoUrl(request.getVideoUrl());

        exercise = exerciseRepository.save(exercise);
        return ResponseEntity.ok(ExerciseDTO.builder()
                .id(exercise.getId())
                .name(exercise.getName())
                .description(exercise.getDescription())
                .muscleGroup(exercise.getMuscleGroup())
                .videoUrl(exercise.getVideoUrl())
                .build());
    }

    @DeleteMapping("/exercises/{id}")
    public ResponseEntity<Void> deleteExercise(@PathVariable Long id) {
        exerciseRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/programs")
    public ResponseEntity<List<ProgramDTO>> getAllPrograms() {
        return ResponseEntity.ok(programService.getAllPrograms());
    }

    @PostMapping("/programs")
    public ResponseEntity<ProgramDTO> createProgram(@Valid @RequestBody ProgramRequest request, Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return ResponseEntity.ok(programService.createProgram(request, principal.userId()));
    }

    @PutMapping("/programs/{id}")
    public ResponseEntity<ProgramDTO> updateProgram(@PathVariable Long id, @Valid @RequestBody ProgramRequest request) {
        return ResponseEntity.ok(programService.updateProgram(id, request));
    }

    @DeleteMapping("/programs/{id}")
    public ResponseEntity<Void> deleteProgram(@PathVariable Long id) {
        programService.deleteProgram(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/programs/{id}/exercises")
    public ResponseEntity<ProgramDTO> addExercisesToProgram(@PathVariable Long id, @Valid @RequestBody AddExercisesToProgramRequest request) {
        return ResponseEntity.ok(programService.addExercisesToProgram(id, request));
    }
}