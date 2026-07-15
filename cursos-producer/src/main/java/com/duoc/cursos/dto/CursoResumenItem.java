package com.duoc.cursos.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CursoResumenItem {
    private Long cursoId;
    private String nombreCurso;
    private BigDecimal costo;
}
