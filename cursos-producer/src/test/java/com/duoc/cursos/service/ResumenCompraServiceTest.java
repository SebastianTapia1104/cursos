package com.duoc.cursos.service;

import com.duoc.cursos.dto.CursoResumenItem;
import com.duoc.cursos.dto.InscripcionMensaje;
import com.duoc.cursos.dto.ResumenCompraResponse;
import com.duoc.cursos.entity.ResumenCompra;
import com.duoc.cursos.exception.ResourceNotFoundException;
import com.duoc.cursos.repository.ResumenCompraRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumenCompraServiceTest {

    @Mock
    private ResumenCompraRepository resumenCompraRepository;

    @InjectMocks
    private ResumenCompraService resumenCompraService;

    @Test
    void guardarDesdeMensajeCreaRegistro() {
        InscripcionMensaje mensaje = InscripcionMensaje.builder()
                .inscripcionId(1L)
                .numeroResumen(10L)
                .nombreEstudiante("Pedro")
                .emailEstudiante("pedro@duoc.cl")
                .totalPagar(new BigDecimal("150000"))
                .cursos(List.of(CursoResumenItem.builder()
                        .cursoId(1L)
                        .nombreCurso("Spring")
                        .costo(new BigDecimal("150000"))
                        .build()))
                .build();

        when(resumenCompraRepository.existsByNumeroResumen(10L)).thenReturn(false);
        when(resumenCompraRepository.save(any())).thenAnswer(inv -> {
            ResumenCompra r = inv.getArgument(0);
            r.setId(5L);
            return r;
        });

        ResumenCompraResponse response = resumenCompraService.guardarDesdeMensaje(mensaje);
        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getEstado()).isEqualTo("PROCESADO");
        assertThat(response.getDetalleCursos()).contains("Spring");
    }

    @Test
    void guardarDesdeMensajeIdempotente() {
        ResumenCompra existente = ResumenCompra.builder()
                .id(1L)
                .numeroResumen(10L)
                .inscripcionId(1L)
                .nombreEstudiante("Pedro")
                .emailEstudiante("pedro@duoc.cl")
                .totalPagar(new BigDecimal("100"))
                .detalleCursos("Spring")
                .fechaProcesado(LocalDateTime.now())
                .estado("PROCESADO")
                .build();

        when(resumenCompraRepository.existsByNumeroResumen(10L)).thenReturn(true);
        when(resumenCompraRepository.findByNumeroResumen(10L)).thenReturn(Optional.of(existente));

        InscripcionMensaje mensaje = InscripcionMensaje.builder().numeroResumen(10L).build();
        ResumenCompraResponse response = resumenCompraService.guardarDesdeMensaje(mensaje);
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void obtenerPorNumeroNoEncontrado() {
        when(resumenCompraRepository.findByNumeroResumen(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> resumenCompraService.obtenerPorNumero(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listar() {
        when(resumenCompraRepository.findAll()).thenReturn(List.of(
                ResumenCompra.builder()
                        .id(1L)
                        .numeroResumen(1L)
                        .inscripcionId(1L)
                        .nombreEstudiante("A")
                        .emailEstudiante("a@a.cl")
                        .totalPagar(BigDecimal.TEN)
                        .detalleCursos("x")
                        .fechaProcesado(LocalDateTime.now())
                        .estado("PROCESADO")
                        .build()
        ));
        assertThat(resumenCompraService.listar()).hasSize(1);
    }
}
