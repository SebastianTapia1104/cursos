package com.duoc.cursos.service;

import com.duoc.cursos.dto.InscripcionRequest;
import com.duoc.cursos.dto.InscripcionResponse;
import com.duoc.cursos.entity.Curso;
import com.duoc.cursos.entity.Inscripcion;
import com.duoc.cursos.messaging.InscripcionMessagePublisher;
import com.duoc.cursos.repository.InscripcionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InscripcionServiceTest {

    @Mock private InscripcionRepository inscripcionRepository;
    @Mock private CursoService cursoService;
    @Mock private InscripcionMessagePublisher messagePublisher;

    @TempDir Path tempDir;

    private InscripcionService inscripcionService;
    private EfsStorageService efsStorageService;

    @BeforeEach
    void setUp() {
        efsStorageService = new EfsStorageService();
        try {
            var field = EfsStorageService.class.getDeclaredField("basePath");
            field.setAccessible(true);
            field.set(efsStorageService, tempDir.toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        inscripcionService = new InscripcionService(
                inscripcionRepository, cursoService, messagePublisher, efsStorageService
        );
    }

    @Test
    void crearInscripcionGeneraArchivoYPublica() {
        Curso curso = Curso.builder()
                .id(1L)
                .nombre("Spring")
                .instructor("Ana")
                .duracionHoras(10)
                .costo(new BigDecimal("1000"))
                .build();

        when(cursoService.buscar(1L)).thenReturn(curso);
        when(inscripcionRepository.count()).thenReturn(0L);
        when(inscripcionRepository.save(any(Inscripcion.class))).thenAnswer(inv -> {
            Inscripcion i = inv.getArgument(0);
            if (i.getId() == null) {
                i.setId(1L);
            }
            return i;
        });
        doNothing().when(messagePublisher).publish(any());

        InscripcionRequest request = new InscripcionRequest();
        request.setNombreEstudiante("Pedro");
        request.setEmailEstudiante("pedro@duoc.cl");
        request.setCursoIds(List.of(1L));

        InscripcionResponse response = inscripcionService.crear(request);
        assertThat(response.getNumeroResumen()).isEqualTo(1L);
        assertThat(response.getTotalPagar()).isEqualByComparingTo("1000");
        assertThat(response.getEfsPath()).isNotBlank();
        assertThat(response.getS3Key()).isNotBlank();
        assertThat(response.getMensajeCola()).contains("cola");
        assertThat(efsStorageService.fileExists(response.getEfsPath())).isTrue();
    }

    @Test
    void obtenerYListar() {
        Inscripcion insc = Inscripcion.builder()
                .id(1L)
                .numeroResumen(1L)
                .nombreEstudiante("Pedro")
                .emailEstudiante("pedro@duoc.cl")
                .totalPagar(new BigDecimal("1000"))
                .fechaInscripcion(java.time.LocalDateTime.now())
                .uploadedToS3(false)
                .build();

        when(inscripcionRepository.findByNumeroResumen(1L)).thenReturn(Optional.of(insc));
        when(inscripcionRepository.findAll()).thenReturn(List.of(insc));

        assertThat(inscripcionService.obtenerPorNumeroResumen(1L).getEmailEstudiante()).isEqualTo("pedro@duoc.cl");
        assertThat(inscripcionService.listar()).hasSize(1);
    }
}
