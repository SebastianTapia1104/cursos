package com.duoc.cursos.controller;

import com.duoc.cursos.dto.InscripcionRequest;
import com.duoc.cursos.dto.InscripcionResponse;
import com.duoc.cursos.service.InscripcionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscripciones")
@Tag(name = "Inscripciones", description = "Inscripcion a cursos y resumen (Semana 1 + cola Semana 7)")
@SecurityRequirement(name = "bearerAuth")
public class InscripcionController {

    private final InscripcionService inscripcionService;

    public InscripcionController(InscripcionService inscripcionService) {
        this.inscripcionService = inscripcionService;
    }

    @PostMapping
    @Operation(summary = "Inscribir estudiante en uno o mas cursos, generar archivo y enviar a cola MQ")
    public ResponseEntity<InscripcionResponse> crear(@Valid @RequestBody InscripcionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inscripcionService.crear(request));
    }

    @GetMapping
    @Operation(summary = "Listar inscripciones")
    public ResponseEntity<List<InscripcionResponse>> listar() {
        return ResponseEntity.ok(inscripcionService.listar());
    }

    @GetMapping("/{numeroResumen}")
    @Operation(summary = "Obtener inscripcion por numero de resumen")
    public ResponseEntity<InscripcionResponse> obtener(@PathVariable Long numeroResumen) {
        return ResponseEntity.ok(inscripcionService.obtenerPorNumeroResumen(numeroResumen));
    }

    @GetMapping("/{numeroResumen}/archivo-local")
    @Operation(summary = "Descargar archivo fisico local del resumen de inscripcion")
    public ResponseEntity<ByteArrayResource> descargarLocal(@PathVariable Long numeroResumen) {
        byte[] data = inscripcionService.leerArchivoLocal(numeroResumen);
        ByteArrayResource resource = new ByteArrayResource(data);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=resumen-" + numeroResumen + ".txt")
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(data.length)
                .body(resource);
    }
}
