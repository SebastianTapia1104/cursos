package com.duoc.cursos.controller;

import com.duoc.cursos.security.model.AuthResponse;
import com.duoc.cursos.security.model.LoginRequest;
import com.duoc.cursos.security.model.RegisterRequest;
import com.duoc.cursos.security.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion", description = "Login/registro JWT y puente hacia IDaaS Azure")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar usuario (roles: ESTUDIANTE, INSTRUCTOR, ADMIN)")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        String token = authService.register(request);
        return ResponseEntity.ok(new AuthResponse(token, "Bearer", request.getUsername().trim().toLowerCase()));
    }

    @PostMapping("/login")
    @Operation(summary = "Login local JWT (desarrollo / fallback IDaaS)")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new AuthResponse(token, "Bearer", request.getUsername().trim().toLowerCase()));
    }
}
