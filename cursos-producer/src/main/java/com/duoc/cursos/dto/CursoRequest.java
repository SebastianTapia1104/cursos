package com.duoc.cursos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CursoRequest {
    @NotBlank
    private String nombre;

    @NotBlank
    private String instructor;

    @NotNull
    @Min(1)
    private Integer duracionHoras;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal costo;

    private String descripcion;
}
