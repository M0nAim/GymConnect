package com.gymconnect.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramDTO {

    private Long id;
    private String name;
    private String description;
    private Long coachId;
    private String coachName;
    private List<ExerciseInProgramDTO> exercises;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExerciseInProgramDTO {
        private Long exerciseId;
        private String exerciseName;
        private Integer sets;
        private Integer reps;
        private Integer orderIndex;
    }
}