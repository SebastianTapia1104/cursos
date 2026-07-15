package com.duoc.cursosconsumer.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla alimentada por el consumidor RabbitMQ con el resumen de compra.
 */
@Entity
@Table(name = "resumen_compra")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenCompra {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private Long numeroResumen;

	@Column(nullable = false)
	private Long inscripcionId;

	@Column(nullable = false, length = 120)
	private String nombreEstudiante;

	@Column(nullable = false, length = 120)
	private String emailEstudiante;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal totalPagar;

	@Column(nullable = false, length = 2000)
	private String detalleCursos;

	@Column(nullable = false)
	private LocalDateTime fechaProcesado;

	@Column(nullable = false, length = 50)
	private String estado;

	@Column(length = 500)
	private String s3Key;
}
