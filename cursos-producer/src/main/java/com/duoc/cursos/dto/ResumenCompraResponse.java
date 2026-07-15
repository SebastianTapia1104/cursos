package com.duoc.cursos.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ResumenCompraResponse {
    private Long id;
    private Long numeroResumen;
    private Long inscripcionId;
    private String nombreEstudiante;
    private String emailEstudiante;
    private BigDecimal totalPagar;
    private String detalleCursos;
    private LocalDateTime fechaProcesado;
    private String estado;
}
