package com.duoc.cursos.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tabla alimentada por el consumidor RabbitMQ con el resumen de compra (Semana 7).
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
}
