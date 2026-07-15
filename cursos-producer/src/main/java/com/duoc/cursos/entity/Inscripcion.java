package com.duoc.cursos.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "inscripciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numero de resumen usado como carpeta en S3. */
    @Column(nullable = false, unique = true)
    private Long numeroResumen;

    @Column(nullable = false, length = 120)
    private String nombreEstudiante;

    @Column(nullable = false, length = 120)
    private String emailEstudiante;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPagar;

    @Column(nullable = false)
    private LocalDateTime fechaInscripcion;

    @Column(length = 500)
    private String rutaArchivoLocal;

    @Column(length = 500)
    private String efsPath;

    @Column(length = 500)
    private String s3Key;

    @Column(length = 200)
    private String fileName;

    @Builder.Default
    @Column(nullable = false)
    private Boolean uploadedToS3 = false;

    @Builder.Default
    @OneToMany(mappedBy = "inscripcion", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<InscripcionDetalle> detalles = new ArrayList<>();

    public void addDetalle(InscripcionDetalle detalle) {
        detalles.add(detalle);
        detalle.setInscripcion(this);
    }
}
