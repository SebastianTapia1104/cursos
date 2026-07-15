package com.duoc.cursos.service;

import com.duoc.cursos.dto.CursoResumenItem;
import com.duoc.cursos.dto.InscripcionMensaje;
import com.duoc.cursos.dto.InscripcionRequest;
import com.duoc.cursos.dto.InscripcionResponse;
import com.duoc.cursos.entity.Curso;
import com.duoc.cursos.entity.Inscripcion;
import com.duoc.cursos.entity.InscripcionDetalle;
import com.duoc.cursos.exception.ResourceNotFoundException;
import com.duoc.cursos.messaging.InscripcionMessagePublisher;
import com.duoc.cursos.repository.InscripcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final CursoService cursoService;
    private final InscripcionMessagePublisher messagePublisher;
    private final EfsStorageService efsStorageService;

    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            CursoService cursoService,
            InscripcionMessagePublisher messagePublisher,
            EfsStorageService efsStorageService
    ) {
        this.inscripcionRepository = inscripcionRepository;
        this.cursoService = cursoService;
        this.messagePublisher = messagePublisher;
        this.efsStorageService = efsStorageService;
    }

    @Transactional
    public InscripcionResponse crear(InscripcionRequest request) {
        List<Curso> cursos = new ArrayList<>();
        for (Long cursoId : request.getCursoIds()) {
            cursos.add(cursoService.buscar(cursoId));
        }

        BigDecimal total = cursos.stream()
                .map(Curso::getCosto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long numeroResumen = inscripcionRepository.count() + 1;

        Inscripcion inscripcion = Inscripcion.builder()
                .numeroResumen(numeroResumen)
                .nombreEstudiante(request.getNombreEstudiante().trim())
                .emailEstudiante(request.getEmailEstudiante().trim().toLowerCase())
                .totalPagar(total)
                .fechaInscripcion(LocalDateTime.now())
                .uploadedToS3(false)
                .build();

        for (Curso curso : cursos) {
            InscripcionDetalle detalle = InscripcionDetalle.builder()
                    .cursoId(curso.getId())
                    .nombreCurso(curso.getNombre())
                    .costo(curso.getCosto())
                    .build();
            inscripcion.addDetalle(detalle);
        }

        Inscripcion guardada = inscripcionRepository.save(inscripcion);

        String relativePath = buildRelativePath(guardada);
        String fileName = "resumen" + guardada.getNumeroResumen() + ".txt";
        byte[] contenido = generarContenidoResumen(guardada).getBytes(StandardCharsets.UTF_8);
        efsStorageService.writeFile(relativePath, contenido);

        guardada.setFileName(fileName);
        guardada.setEfsPath(relativePath);
        guardada.setS3Key(relativePath);
        guardada.setRutaArchivoLocal(relativePath);
        inscripcionRepository.save(guardada);

        InscripcionMensaje mensaje = toMensaje(guardada);
        messagePublisher.publish(mensaje);

        InscripcionResponse response = toResponse(guardada);
        response.setMensajeCola("Inscripcion enviada a cola MQ para subir resumen a S3");
        return response;
    }

    @Transactional(readOnly = true)
    public InscripcionResponse obtenerPorNumeroResumen(Long numeroResumen) {
        return toResponse(buscarPorNumero(numeroResumen));
    }

    @Transactional(readOnly = true)
    public List<InscripcionResponse> listar() {
        return inscripcionRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Inscripcion buscarPorNumero(Long numeroResumen) {
        return inscripcionRepository.findByNumeroResumen(numeroResumen)
                .orElseThrow(() -> new ResourceNotFoundException("Inscripcion no encontrada: " + numeroResumen));
    }

    public byte[] leerArchivoLocal(Long numeroResumen) {
        Inscripcion inscripcion = buscarPorNumero(numeroResumen);
        if (inscripcion.getEfsPath() == null || inscripcion.getEfsPath().isBlank()) {
            throw new ResourceNotFoundException("Archivo EFS no generado para resumen " + numeroResumen);
        }
        return efsStorageService.readFile(inscripcion.getEfsPath());
    }

    public String regenerarArchivoLocal(Long numeroResumen, String contenido) {
        Inscripcion inscripcion = buscarPorNumero(numeroResumen);
        String relativePath = inscripcion.getEfsPath() != null
                ? inscripcion.getEfsPath()
                : buildRelativePath(inscripcion);
        efsStorageService.writeFile(relativePath, contenido.getBytes(StandardCharsets.UTF_8));
        inscripcion.setEfsPath(relativePath);
        inscripcion.setS3Key(relativePath);
        inscripcion.setRutaArchivoLocal(relativePath);
        inscripcionRepository.save(inscripcion);
        return relativePath;
    }

    public InscripcionMensaje toMensajePublico(InscripcionResponse insc) {
        return InscripcionMensaje.builder()
                .inscripcionId(insc.getId())
                .numeroResumen(insc.getNumeroResumen())
                .nombreEstudiante(insc.getNombreEstudiante())
                .emailEstudiante(insc.getEmailEstudiante())
                .totalPagar(insc.getTotalPagar())
                .cursos(insc.getCursos())
                .fileName(insc.getFileName())
                .efsPath(insc.getEfsPath())
                .s3Key(insc.getS3Key())
                .build();
    }

    private String buildRelativePath(Inscripcion inscripcion) {
        String yyyyMM = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String estudiante = sanitize(inscripcion.getEmailEstudiante());
        return yyyyMM + "/" + estudiante + "/resumen" + inscripcion.getNumeroResumen() + ".txt";
    }

    private String sanitize(String value) {
        if (value == null || value.isBlank()) {
            return "sin-email";
        }
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9@.\\-_]", "_");
    }

    private String generarContenidoResumen(Inscripcion inscripcion) {
        StringBuilder sb = new StringBuilder();
        sb.append("========== RESUMEN DE INSCRIPCION ==========").append(System.lineSeparator());
        sb.append("Numero resumen: ").append(inscripcion.getNumeroResumen()).append(System.lineSeparator());
        sb.append("Estudiante: ").append(inscripcion.getNombreEstudiante()).append(System.lineSeparator());
        sb.append("Email: ").append(inscripcion.getEmailEstudiante()).append(System.lineSeparator());
        sb.append("Fecha: ").append(inscripcion.getFechaInscripcion()).append(System.lineSeparator());
        sb.append("---------- Cursos ----------").append(System.lineSeparator());
        for (InscripcionDetalle detalle : inscripcion.getDetalles()) {
            sb.append("- ").append(detalle.getNombreCurso())
                    .append(" | Costo: $").append(detalle.getCosto())
                    .append(System.lineSeparator());
        }
        sb.append("TOTAL A PAGAR: $").append(inscripcion.getTotalPagar()).append(System.lineSeparator());
        sb.append("============================================");
        return sb.toString();
    }

    private InscripcionMensaje toMensaje(Inscripcion inscripcion) {
        List<CursoResumenItem> cursos = inscripcion.getDetalles().stream()
                .map(d -> CursoResumenItem.builder()
                        .cursoId(d.getCursoId())
                        .nombreCurso(d.getNombreCurso())
                        .costo(d.getCosto())
                        .build())
                .toList();

        return InscripcionMensaje.builder()
                .inscripcionId(inscripcion.getId())
                .numeroResumen(inscripcion.getNumeroResumen())
                .nombreEstudiante(inscripcion.getNombreEstudiante())
                .emailEstudiante(inscripcion.getEmailEstudiante())
                .totalPagar(inscripcion.getTotalPagar())
                .cursos(cursos)
                .fileName(inscripcion.getFileName())
                .efsPath(inscripcion.getEfsPath())
                .s3Key(inscripcion.getS3Key())
                .build();
    }

    private InscripcionResponse toResponse(Inscripcion inscripcion) {
        List<CursoResumenItem> cursos = inscripcion.getDetalles().stream()
                .map(d -> CursoResumenItem.builder()
                        .cursoId(d.getCursoId())
                        .nombreCurso(d.getNombreCurso())
                        .costo(d.getCosto())
                        .build())
                .toList();

        return InscripcionResponse.builder()
                .id(inscripcion.getId())
                .numeroResumen(inscripcion.getNumeroResumen())
                .nombreEstudiante(inscripcion.getNombreEstudiante())
                .emailEstudiante(inscripcion.getEmailEstudiante())
                .cursos(cursos)
                .totalPagar(inscripcion.getTotalPagar())
                .fechaInscripcion(inscripcion.getFechaInscripcion())
                .rutaArchivoLocal(inscripcion.getRutaArchivoLocal())
                .fileName(inscripcion.getFileName())
                .efsPath(inscripcion.getEfsPath())
                .s3Key(inscripcion.getS3Key())
                .build();
    }
}
