package com.gymconnect.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class AddExercisesToProgramRequest {
    private List<ProgramExerciseRequest> exercises;
}