package com.mitocode.academy.handler;

import com.mitocode.academy.security.JwtProvider;
import com.mitocode.academy.security.model.AuthRequest;
import com.mitocode.academy.security.model.AuthResponse;
import com.mitocode.academy.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Component
@RequiredArgsConstructor
public class LoginHandler {

    private final IUserService userService;
    private final JwtProvider jwtProvider;
    private final BCryptPasswordEncoder passwordEncoder;

    @Operation(
            summary = "Iniciar sesión", description = "Autentica un usuario y retorna un token JWT",
            requestBody = @RequestBody(description = "Credenciales del usuario", required = true, content = @Content(schema = @Schema(implementation = AuthRequest.class))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Autenticación exitosa", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
            }
    )
    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(AuthRequest.class)
                .flatMap(authRequest -> userService.findOneByUsername(authRequest.getUsername())
                        .filter(user -> passwordEncoder.matches(authRequest.getPassword(), user.getPassword()))
                        .map(user -> new AuthResponse(jwtProvider.generateToken(user)))
                        .flatMap(authResponse -> ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(authResponse))
                        .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials")))
                );
    }
}
