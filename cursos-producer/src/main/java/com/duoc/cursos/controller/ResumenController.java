package com.duoc.cursos.controller;

import com.duoc.cursos.service.ResumenStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/resumenes")
@Tag(name = "Resumenes Cloud", description = "Subir/modificar/descargar/borrar resumenes en S3 o storage local (Semana 2)")
@SecurityRequirement(name = "bearerAuth")
public class ResumenController {

    private final ResumenStorageService resumenStorageService;

    public ResumenController(ResumenStorageService resumenStorageService) {
        this.resumenStorageService = resumenStorageService;
    }

    @PostMapping("/{numeroResumen}/upload")
    @Operation(summary = "Subir resumen de inscripcion a bucket/carpeta {numeroResumen}")
    public ResponseEntity<Map<String, Object>> subir(@PathVariable Long numeroResumen) {
        return ResponseEntity.ok(resumenStorageService.subir(numeroResumen));
    }

    @PostMapping(value = "/{numeroResumen}/upload-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir un archivo multipart como resumen")
    public ResponseEntity<Map<String, Object>> subirArchivo(
            @PathVariable Long numeroResumen,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(resumenStorageService.subirArchivo(numeroResumen, file));
    }

    @GetMapping("/{numeroResumen}/download")
    @Operation(summary = "Descargar resumen del almacenamiento cloud")
    public ResponseEntity<ByteArrayResource> descargar(@PathVariable Long numeroResumen) {
        byte[] data = resumenStorageService.descargar(numeroResumen);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=resumen-" + numeroResumen + ".txt")
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(data.length)
                .body(new ByteArrayResource(data));
    }

    @PutMapping("/{numeroResumen}")
    @Operation(summary = "Modificar contenido del resumen en almacenamiento cloud")
    public ResponseEntity<Map<String, Object>> modificar(
            @PathVariable Long numeroResumen,
            @RequestBody String contenido
    ) {
        return ResponseEntity.ok(resumenStorageService.modificar(numeroResumen, contenido));
    }

    @DeleteMapping("/{numeroResumen}")
    @Operation(summary = "Borrar resumen del almacenamiento cloud")
    public ResponseEntity<Map<String, Object>> borrar(@PathVariable Long numeroResumen) {
        return ResponseEntity.ok(resumenStorageService.borrar(numeroResumen));
    }
}
