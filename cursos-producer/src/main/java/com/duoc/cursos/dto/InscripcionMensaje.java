package com.duoc.cursos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionMensaje {
    private Long inscripcionId;
    private Long numeroResumen;
    private String nombreEstudiante;
    private String emailEstudiante;
    private BigDecimal totalPagar;
    private List<CursoResumenItem> cursos;
    private String fileName;
    private String efsPath;
    private String s3Key;
}
