package com.gymconnect.service;

import com.gymconnect.dto.request.*;
import com.gymconnect.dto.response.ProgramDTO;
import com.gymconnect.model.*;
import com.gymconnect.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProgramService {

    private final ProgramRepository programRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final ProgramExerciseRepository programExerciseRepository;
    private final SessionRepository sessionRepository;

    public ProgramService(ProgramRepository programRepository, ExerciseRepository exerciseRepository,
                        UserRepository userRepository, ProgramExerciseRepository programExerciseRepository,
                        SessionRepository sessionRepository) {
        this.programRepository = programRepository;
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
        this.programExerciseRepository = programExerciseRepository;
        this.sessionRepository = sessionRepository;
    }

    public List<ProgramDTO> getAllPrograms() {
        return programRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ProgramDTO getProgramById(Long id) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Program not found"));
        return toDTO(program);
    }

    @Transactional
    public ProgramDTO createProgram(ProgramRequest request, Long coachId) {
        User coach = userRepository.findById(coachId)
                .orElseThrow(() -> new IllegalArgumentException("Coach not found"));

        Program program = Program.builder()
                .name(request.getName())
                .description(request.getDescription())
                .coach(coach)
                .build();

        program = programRepository.save(program);
        return toDTO(program);
    }

    @Transactional
    public ProgramDTO updateProgram(Long id, ProgramRequest request) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Program not found"));

        program.setName(request.getName());
        program.setDescription(request.getDescription());

        program = programRepository.save(program);
        return toDTO(program);
    }

    @Transactional
    public void deleteProgram(Long id) {
        programRepository.deleteById(id);
    }

    @Transactional
    public ProgramDTO addExercisesToProgram(Long programId, AddExercisesToProgramRequest request) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new IllegalArgumentException("Program not found"));

        for (ProgramExerciseRequest exerciseReq : request.getExercises()) {
            Exercise exercise = exerciseRepository.findById(exerciseReq.getExerciseId())
                    .orElseThrow(() -> new IllegalArgumentException("Exercise not found"));

            ProgramExercise programExercise = ProgramExercise.builder()
                    .program(program)
                    .exercise(exercise)
                    .sets(exerciseReq.getSets())
                    .reps(exerciseReq.getReps())
                    .orderIndex(exerciseReq.getOrderIndex())
                    .build();

            programExerciseRepository.save(programExercise);
        }

        return toDTO(program);
    }

    public List<ProgramDTO> getProgramsByUserId(Long userId) {
        return programRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private ProgramDTO toDTO(Program program) {
        List<ProgramDTO.ExerciseInProgramDTO> exercises = programExerciseRepository
                .findByProgramIdOrderByOrderIndexAsc(program.getId())
                .stream()
                .map(pe -> ProgramDTO.ExerciseInProgramDTO.builder()
                        .exerciseId(pe.getExercise().getId())
                        .exerciseName(pe.getExercise().getName())
                        .sets(pe.getSets())
                        .reps(pe.getReps())
                        .orderIndex(pe.getOrderIndex())
                        .build())
                .collect(Collectors.toList());

        return ProgramDTO.builder()
                .id(program.getId())
                .name(program.getName())
                .description(program.getDescription())
                .coachId(program.getCoach() != null ? program.getCoach().getId() : null)
                .coachName(program.getCoach() != null ? program.getCoach().getName() : null)
                .exercises(exercises)
                .build();
    }
}