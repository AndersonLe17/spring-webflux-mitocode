package com.mitocode.academy.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EnrollmentDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @NotNull(message = "La fecha de matrícula no puede ser nula")
    private LocalDateTime enrollmentDate;

    @NotNull(message = "El estudiante es obligatorio")
    private StudentIdDTO student;

    @NotNull(message = "La lista de cursos es obligatoria")
    private List<CourseIdDTO> courses;

    @NotNull(message = "El estado es obligatorio")
    private Boolean status;
}
