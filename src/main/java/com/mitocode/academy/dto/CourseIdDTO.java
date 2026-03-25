package com.mitocode.academy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseIdDTO {

    @Schema(description = "ID del curso", required = true)
    @NotEmpty(message = "El ID del curso es obligatorio")
    private String id;
}
