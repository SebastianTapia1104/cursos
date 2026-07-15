package com.duoc.cursosconsumer.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoResumenItem {
	private Long cursoId;
	private String nombreCurso;
	private BigDecimal costo;
}
