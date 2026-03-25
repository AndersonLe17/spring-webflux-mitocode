package com.mitocode.academy.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @NotEmpty(message = "El nombre del curso no puede estar vacío")
    @Size(min = 3, max = 100, message = "El nombre del curso debe tener entre 3 y 100 caracteres")
    private String name;

    @NotEmpty(message = "Las siglas no pueden estar vacías")
    @Size(min = 2, max = 10, message = "Las siglas deben tener entre 2 y 10 caracteres")
    private String acronym;

    @NotNull(message = "El estado no puede ser nulo")
    private Boolean status;
}
