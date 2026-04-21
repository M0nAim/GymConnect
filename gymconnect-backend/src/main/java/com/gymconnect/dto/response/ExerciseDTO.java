package com.gymconnect.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseDTO {

    private Long id;
    private String name;
    private String description;
    private String muscleGroup;
    private String videoUrl;
    private Long createdBy;
}