package com.duoc.cursos.service;

import com.duoc.cursos.dto.CursoResumenItem;
import com.duoc.cursos.dto.InscripcionMensaje;
import com.duoc.cursos.dto.ResumenCompraResponse;
import com.duoc.cursos.entity.ResumenCompra;
import com.duoc.cursos.exception.ResourceNotFoundException;
import com.duoc.cursos.repository.ResumenCompraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResumenCompraService {

    private final ResumenCompraRepository resumenCompraRepository;

    public ResumenCompraService(ResumenCompraRepository resumenCompraRepository) {
        this.resumenCompraRepository = resumenCompraRepository;
    }

    @Transactional
    public ResumenCompraResponse guardarDesdeMensaje(InscripcionMensaje mensaje) {
        if (resumenCompraRepository.existsByNumeroResumen(mensaje.getNumeroResumen())) {
            return toResponse(resumenCompraRepository.findByNumeroResumen(mensaje.getNumeroResumen()).orElseThrow());
        }

        String detalle = mensaje.getCursos() == null ? "" : mensaje.getCursos().stream()
                .map(c -> c.getNombreCurso() + " ($" + c.getCosto() + ")")
                .collect(Collectors.joining("; "));

        ResumenCompra resumen = ResumenCompra.builder()
                .numeroResumen(mensaje.getNumeroResumen())
                .inscripcionId(mensaje.getInscripcionId())
                .nombreEstudiante(mensaje.getNombreEstudiante())
                .emailEstudiante(mensaje.getEmailEstudiante())
                .totalPagar(mensaje.getTotalPagar())
                .detalleCursos(detalle)
                .fechaProcesado(LocalDateTime.now())
                .estado("PROCESADO")
                .build();

        return toResponse(resumenCompraRepository.save(resumen));
    }

    @Transactional(readOnly = true)
    public List<ResumenCompraResponse> listar() {
        return resumenCompraRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ResumenCompraResponse obtenerPorNumero(Long numeroResumen) {
        return resumenCompraRepository.findByNumeroResumen(numeroResumen)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Resumen de compra no encontrado: " + numeroResumen));
    }

    private ResumenCompraResponse toResponse(ResumenCompra resumen) {
        return ResumenCompraResponse.builder()
                .id(resumen.getId())
                .numeroResumen(resumen.getNumeroResumen())
                .inscripcionId(resumen.getInscripcionId())
                .nombreEstudiante(resumen.getNombreEstudiante())
                .emailEstudiante(resumen.getEmailEstudiante())
                .totalPagar(resumen.getTotalPagar())
                .detalleCursos(resumen.getDetalleCursos())
                .fechaProcesado(resumen.getFechaProcesado())
                .estado(resumen.getEstado())
                .build();
    }
}
