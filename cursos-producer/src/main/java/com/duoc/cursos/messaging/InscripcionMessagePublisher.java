package com.duoc.cursos.messaging;

import com.duoc.cursos.dto.InscripcionMensaje;

public interface InscripcionMessagePublisher {
    void publish(InscripcionMensaje mensaje);
}
