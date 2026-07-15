package com.duoc.cursos.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class InscripcionResponse {
    private Long id;
    private Long numeroResumen;
    private String nombreEstudiante;
    private String emailEstudiante;
    private List<CursoResumenItem> cursos;
    private BigDecimal totalPagar;
    private LocalDateTime fechaInscripcion;
    private String rutaArchivoLocal;
    private String fileName;
    private String efsPath;
    private String s3Key;
    private String mensajeCola;
}
