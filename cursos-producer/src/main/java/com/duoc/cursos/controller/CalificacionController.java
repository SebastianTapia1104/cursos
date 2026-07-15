package com.duoc.cursos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Stub del dominio de calificaciones en tiempo real (extension futura).
 */
@RestController
@RequestMapping("/api/calificaciones")
@Tag(name = "Calificaciones", description = "Stub - calificaciones del instructor")
@SecurityRequirement(name = "bearerAuth")
public class CalificacionController {

    @GetMapping
    @Operation(summary = "Lista calificaciones (stub)")
    public ResponseEntity<List<Map<String, Object>>> listar(
            @RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) String emailEstudiante
    ) {
        return ResponseEntity.ok(List.of(
                Map.of(
                        "id", 1,
                        "cursoId", cursoId != null ? cursoId : 1,
                        "emailEstudiante", emailEstudiante != null ? emailEstudiante : "estudiante@duoc.cl",
                        "nota", 6.5,
                        "estado", "PUBLICADA_STUB"
                )
        ));
    }

    @PostMapping
    @Operation(summary = "Registrar calificacion (stub)")
    public ResponseEntity<Map<String, Object>> registrar(@RequestBody Map<String, Object> body) {
        return ResponseEntity.accepted().body(Map.of(
                "id", 99,
                "recibido", body,
                "mensaje", "Stub: calificacion no persistida. Proximamente WebSocket/cola de notificacion en tiempo real."
        ));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar calificacion (stub)")
    public ResponseEntity<Map<String, Object>> actualizar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.accepted().body(Map.of(
                "id", id,
                "recibido", body,
                "mensaje", "Stub: actualizacion aceptada sin persistencia."
        ));
    }
}
