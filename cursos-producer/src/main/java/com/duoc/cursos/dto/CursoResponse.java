package com.duoc.cursos.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CursoResponse {
    private Long id;
    private String nombre;
    private String instructor;
    private Integer duracionHoras;
    private BigDecimal costo;
    private String descripcion;
}
