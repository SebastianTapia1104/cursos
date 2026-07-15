package com.duoc.cursos.messaging;

import com.duoc.cursos.dto.InscripcionMensaje;
import com.duoc.cursos.service.ResumenCompraService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

/**
 * Publicador usado cuando RabbitMQ no esta disponible (tests / modo local sin cola).
 * Procesa el mensaje de forma sincrona llamando al mismo servicio del consumidor.
 */
@Service
@ConditionalOnMissingBean(RabbitInscripcionPublisher.class)
public class SyncInscripcionPublisher implements InscripcionMessagePublisher {

    private final ResumenCompraService resumenCompraService;

    public SyncInscripcionPublisher(ResumenCompraService resumenCompraService) {
        this.resumenCompraService = resumenCompraService;
    }

    @Override
    public void publish(InscripcionMensaje mensaje) {
        resumenCompraService.guardarDesdeMensaje(mensaje);
    }
}
