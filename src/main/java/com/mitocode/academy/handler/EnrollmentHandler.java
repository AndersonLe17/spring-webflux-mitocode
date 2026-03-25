package com.mitocode.academy.handler;

import com.mitocode.academy.dto.EnrollmentDTO;
import com.mitocode.academy.model.Enrollment;
import com.mitocode.academy.service.IEnrollmentService;
import com.mitocode.academy.validator.RequestValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.LocalDateTime;

import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Component
@RequiredArgsConstructor
public class EnrollmentHandler {

    private final IEnrollmentService service;
    private final RequestValidator validator;
    private final ModelMapper mapper;

    @Operation(
            summary = "Obtener todas las matrículas", description = "Retorna una lista de matrículas",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            responses = @ApiResponse(responseCode = "200", content = @Content(array = @ArraySchema(schema = @Schema(implementation = EnrollmentDTO.class))))
    )
    public Mono<ServerResponse> findAll(ServerRequest request) {
        return ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(service.findAll()
                        .map(this::convertToDto), EnrollmentDTO.class);
    }

    @Operation(
            summary = "Obtener matrícula", description = "Retorna una matrícula por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID de la matrícula", required = true, in = ParameterIn.PATH),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Matrícula encontrada", content = @Content(schema = @Schema(implementation = EnrollmentDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Matrícula no encontrada")
            }
    )
    public Mono<ServerResponse> findById(ServerRequest request) {
        String id = request.pathVariable("id");
        return service.findById(id)
                .map(this::convertToDto)
                .flatMap(dto -> ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    @Operation(
            summary = "Registrar matrícula", description = "Registra una nueva matrícula de un estudiante en varios cursos",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            requestBody = @RequestBody(description = "Datos de la matrícula", required = true, content = @Content(schema = @Schema(implementation = EnrollmentDTO.class))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Matrícula registrada con éxito", content = @Content(schema = @Schema(implementation = EnrollmentDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
            }
    )
    public Mono<ServerResponse> save(ServerRequest request) {
        return request.bodyToMono(EnrollmentDTO.class)
                .map(dto -> {
                    if (dto.getEnrollmentDate() == null) {
                        dto.setEnrollmentDate(LocalDateTime.now());
                    }
                    return dto;
                })
                .doOnNext(validator::validate)
                .map(this::convertToEntity)
                .flatMap(service::save)
                .map(this::convertToDto)
                .flatMap(dto -> ServerResponse.created(URI.create("/enrollments/" + dto.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }

    @Operation(
            summary = "Editar matrícula", description = "Editar una matrícula por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID de la matrícula", required = true, in = ParameterIn.PATH),
            requestBody = @RequestBody(description = "Datos de la matrícula", required = true, content = @Content(schema = @Schema(implementation = EnrollmentDTO.class))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Matrícula editada con éxito", content = @Content(schema = @Schema(implementation = EnrollmentDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
            }
    )
    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(EnrollmentDTO.class)
                .doOnNext(validator::validate)
                .map(this::convertToEntity)
                .flatMap(e -> service.update(id, e))
                .map(this::convertToDto)
                .flatMap(dto -> ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    @Operation(
            summary = "Eliminar matrícula", description = "Eliminar una matrícula por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID de la matrícula", required = true, in = ParameterIn.PATH),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Matrícula eliminada"),
                    @ApiResponse(responseCode = "404", description = "Matrícula no encontrada")
            }
    )
    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return service.delete(id)
                .flatMap(result -> result ? ok().build() : ServerResponse.notFound().build());
    }

    private EnrollmentDTO convertToDto(Enrollment model) {
        return mapper.map(model, EnrollmentDTO.class);
    }

    private Enrollment convertToEntity(EnrollmentDTO dto) {
        return mapper.map(dto, Enrollment.class);
    }
}
