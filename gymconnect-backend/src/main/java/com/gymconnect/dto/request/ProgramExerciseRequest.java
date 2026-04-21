package com.gymconnect.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProgramExerciseRequest {

    @NotNull(message = "Exercise ID is required")
    private Long exerciseId;

    private Integer sets;
    private Integer reps;
    private Integer orderIndex;
}