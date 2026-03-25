package com.mitocode.academy.handler;

import com.mitocode.academy.dto.StudentDTO;
import com.mitocode.academy.model.Student;
import com.mitocode.academy.service.IStudentService;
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

import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Component
@RequiredArgsConstructor
public class StudentHandler {

    private final IStudentService service;
    private final RequestValidator validator;
    private final ModelMapper mapper;

    @Operation(
            summary = "Obtener todos los estudiantes", description = "Retorna una lista de estudiantes",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "sort", description = "Dirección de ordenamiento (asc/desc)", in = ParameterIn.QUERY),
            responses = @ApiResponse(responseCode = "200", content = @Content(array = @ArraySchema(schema = @Schema(implementation = StudentDTO.class))))
    )
    public Mono<ServerResponse> findAll(ServerRequest request) {
        String direction = request.queryParam("sort").orElse(null);
        if (direction != null) {
            return ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(service.findAllOrderedByAge(direction)
                            .map(this::convertToDto), StudentDTO.class);
        }
        return ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(service.findAll()
                        .map(this::convertToDto), StudentDTO.class);
    }

    @Operation(
            summary = "Obtener estudiante", description = "Retorna un estudiante por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID del estudiante", required = true, in = ParameterIn.PATH),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estudiante encontrado", content = @Content(schema = @Schema(implementation = StudentDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Estudiante no encontrado")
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
            summary = "Registrar estudiante", description = "Registra un estudiante",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            requestBody = @RequestBody(description = "Datos del estudiante", required = true, content = @Content(schema = @Schema(implementation = StudentDTO.class))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estudiante creado con éxito", content = @Content(schema = @Schema(implementation = StudentDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
            }
    )
    public Mono<ServerResponse> save(ServerRequest request) {
        return request.bodyToMono(StudentDTO.class)
                .doOnNext(validator::validate)
                .map(this::convertToEntity)
                .flatMap(service::save)
                .map(this::convertToDto)
                .flatMap(dto -> ServerResponse.created(URI.create("/students/" + dto.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }

    @Operation(
            summary = "Editar estudiante", description = "Editar un estudiante por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID del estudiante", required = true, in = ParameterIn.PATH),
            requestBody = @RequestBody(description = "Datos del estudiante", required = true, content = @Content(schema = @Schema(implementation = StudentDTO.class))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estudiante editado con éxito", content = @Content(schema = @Schema(implementation = StudentDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
            }
    )
    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(StudentDTO.class)
                .doOnNext(validator::validate)
                .map(this::convertToEntity)
                .flatMap(s -> service.update(id, s))
                .map(this::convertToDto)
                .flatMap(dto -> ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    @Operation(
            summary = "Eliminar estudiante", description = "Eliminar un estudiante por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID del estudiante", required = true, in = ParameterIn.PATH),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estudiante eliminado"),
                    @ApiResponse(responseCode = "404", description = "Estudiante no encontrado")
            }
    )
    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return service.delete(id)
                .flatMap(result -> result ? ok().build() : ServerResponse.notFound().build());
    }

    private StudentDTO convertToDto(Student model) {
        return mapper.map(model, StudentDTO.class);
    }

    private Student convertToEntity(StudentDTO dto) {
        return mapper.map(dto, Student.class);
    }
}
