package com.duoc.cursos.bff;

import com.duoc.cursos.dto.InscripcionMensaje;
import com.duoc.cursos.dto.InscripcionResponse;
import com.duoc.cursos.dto.ResumenCompraResponse;
import com.duoc.cursos.messaging.InscripcionMessagePublisher;
import com.duoc.cursos.service.InscripcionService;
import com.duoc.cursos.service.ResumenCompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Orquestacion de produccion hacia RabbitMQ.
 * El consumo pull queda en el microservicio cursos-consumer (POST /api/mensajes).
 */
@RestController
@RequestMapping("/api/bff/colas")
@Tag(name = "BFF Colas", description = "Orquestacion del productor RabbitMQ")
@SecurityRequirement(name = "bearerAuth")
public class BffColaController {

    private final InscripcionService inscripcionService;
    private final InscripcionMessagePublisher messagePublisher;
    private final ResumenCompraService resumenCompraService;

    public BffColaController(
            InscripcionService inscripcionService,
            InscripcionMessagePublisher messagePublisher,
            ResumenCompraService resumenCompraService
    ) {
        this.inscripcionService = inscripcionService;
        this.messagePublisher = messagePublisher;
        this.resumenCompraService = resumenCompraService;
    }

    @PostMapping("/producir/{numeroResumen}")
    @Operation(summary = "Re-publica una inscripcion existente hacia la cola MQ")
    public ResponseEntity<Map<String, Object>> producir(@PathVariable Long numeroResumen) {
        InscripcionResponse insc = inscripcionService.obtenerPorNumeroResumen(numeroResumen);
        InscripcionMensaje mensaje = inscripcionService.toMensajePublico(insc);
        messagePublisher.publish(mensaje);

        return ResponseEntity.ok(Map.of(
                "accion", "PRODUCIR",
                "numeroResumen", numeroResumen,
                "mensaje", "Mensaje publicado en la cola de inscripciones",
                "payload", mensaje,
                "consumo", "Usar POST /api/mensajes en cursos-consumer (via API Gateway)"
        ));
    }

    @GetMapping("/estado")
    @Operation(summary = "Estado agregado de inscripciones y resumenes procesados")
    public ResponseEntity<Map<String, Object>> estado() {
        List<ResumenCompraResponse> resumenes = resumenCompraService.listar();
        List<InscripcionResponse> inscripciones = inscripcionService.listar();
        return ResponseEntity.ok(Map.of(
                "totalInscripciones", inscripciones.size(),
                "totalResumenesProcesados", resumenes.size(),
                "resumenes", resumenes
        ));
    }
}
