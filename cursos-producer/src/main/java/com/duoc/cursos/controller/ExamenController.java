package com.duoc.cursos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Stub del dominio de examenes (extension futura del LMS).
 */
@RestController
@RequestMapping("/api/examenes")
@Tag(name = "Examenes", description = "Stub - gestion de examenes del curso")
@SecurityRequirement(name = "bearerAuth")
public class ExamenController {

    @GetMapping
    @Operation(summary = "Lista examenes (stub)")
    public ResponseEntity<List<Map<String, Object>>> listar(
            @RequestParam(required = false) Long cursoId
    ) {
        return ResponseEntity.ok(List.of(
                Map.of(
                        "id", 1,
                        "cursoId", cursoId != null ? cursoId : 1,
                        "titulo", "Examen parcial (stub)",
                        "estado", "BORRADOR",
                        "nota", "Endpoint stub - pendiente implementacion completa"
                )
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de examen (stub)")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of(
                "id", id,
                "titulo", "Examen stub #" + id,
                "preguntas", List.of(),
                "estado", "BORRADOR"
        ));
    }

    @PostMapping
    @Operation(summary = "Crear examen (stub)")
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Map<String, Object> body) {
        return ResponseEntity.accepted().body(Map.of(
                "id", 99,
                "recibido", body,
                "mensaje", "Stub: examen no persistido. Proximamente entidad Examen + evaluacion en tiempo real."
        ));
    }

    @PostMapping("/{id}/rendir")
    @Operation(summary = "Rendir examen (stub)")
    public ResponseEntity<Map<String, Object>> rendir(
            @PathVariable Long id,
            @RequestBody Map<String, Object> respuestas
    ) {
        return ResponseEntity.accepted().body(Map.of(
                "examenId", id,
                "estado", "ENVIADO_STUB",
                "respuestas", respuestas,
                "mensaje", "Stub: respuesta aceptada sin calificacion real."
        ));
    }
}
