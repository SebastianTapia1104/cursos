package com.duoc.cursos.controller;

import com.duoc.cursos.dto.ResumenCompraResponse;
import com.duoc.cursos.service.ResumenCompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/resumen-compra")
@Tag(name = "Resumen Compra", description = "Tabla alimentada por consumidor RabbitMQ (Semana 7)")
@SecurityRequirement(name = "bearerAuth")
public class ResumenCompraController {

    private final ResumenCompraService resumenCompraService;

    public ResumenCompraController(ResumenCompraService resumenCompraService) {
        this.resumenCompraService = resumenCompraService;
    }

    @GetMapping
    @Operation(summary = "Listar resumenes de compra procesados desde la cola")
    public ResponseEntity<List<ResumenCompraResponse>> listar() {
        return ResponseEntity.ok(resumenCompraService.listar());
    }

    @GetMapping("/{numeroResumen}")
    @Operation(summary = "Obtener resumen de compra por numero")
    public ResponseEntity<ResumenCompraResponse> obtener(@PathVariable Long numeroResumen) {
        return ResponseEntity.ok(resumenCompraService.obtenerPorNumero(numeroResumen));
    }
}
