package com.mitocode.academy.handler;

import com.mitocode.academy.dto.CourseDTO;
import com.mitocode.academy.model.Course;
import com.mitocode.academy.service.ICourseService;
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
public class CourseHandler {

    private final ICourseService service;
    private final RequestValidator validator;
    private final ModelMapper mapper;

    @Operation(
            summary = "Obtener todos los cursos", description = "Retorna una lista de cursos",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            responses = @ApiResponse(responseCode = "200", content = @Content(array = @ArraySchema(schema = @Schema(implementation = CourseDTO.class))))
    )
    public Mono<ServerResponse> findAll(ServerRequest request) {
        return ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(service.findAll()
                        .map(this::convertToDto), CourseDTO.class);
    }

    @Operation(
            summary = "Obtener curso", description = "Retorna un curso por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID del curso", required = true, in = ParameterIn.PATH),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Curso encontrado", content = @Content(schema = @Schema(implementation = CourseDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Curso no encontrado")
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
            summary = "Registrar curso", description = "Registra un curso",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            requestBody = @RequestBody(description = "Datos del curso", required = true, content = @Content(schema = @Schema(implementation = CourseDTO.class))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Curso creado con éxito", content = @Content(schema = @Schema(implementation = CourseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
            }
    )
    public Mono<ServerResponse> save(ServerRequest request) {
        return request.bodyToMono(CourseDTO.class)
                .flatMap(validator::validate)
                .map(this::convertToEntity)
                .flatMap(service::save)
                .map(this::convertToDto)
                .flatMap(dto -> ServerResponse.created(URI.create("/courses/" + dto.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }

    @Operation(
            summary = "Editar curso", description = "Editar un curso por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID del curso", required = true, in = ParameterIn.PATH),
            requestBody = @RequestBody(description = "Datos del curso", required = true, content = @Content(schema = @Schema(implementation = CourseDTO.class))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Curso editado con éxito", content = @Content(schema = @Schema(implementation = CourseDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
            }
    )
    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(CourseDTO.class)
                .flatMap(validator::validate)
                .map(this::convertToEntity)
                .flatMap(c -> service.update(id, c))
                .map(this::convertToDto)
                .flatMap(dto -> ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    @Operation(
            summary = "Eliminar curso", description = "Eliminar un curso por su id",
            security = @SecurityRequirement(name = "Bearer Authentication"),
            parameters = @Parameter(name = "id", description = "ID del curso", required = true, in = ParameterIn.PATH),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Curso eliminado"),
                    @ApiResponse(responseCode = "404", description = "Curso no encontrado")
            }
    )
    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return service.delete(id)
                .flatMap(result -> result ? ok().build() : ServerResponse.notFound().build());
    }

    private CourseDTO convertToDto(Course model) {
        return mapper.map(model, CourseDTO.class);
    }

    private Course convertToEntity(CourseDTO dto) {
        return mapper.map(dto, Course.class);
    }
}
