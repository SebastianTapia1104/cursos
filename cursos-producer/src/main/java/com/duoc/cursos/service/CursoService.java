package com.duoc.cursos.service;

import com.duoc.cursos.dto.CursoRequest;
import com.duoc.cursos.dto.CursoResponse;
import com.duoc.cursos.entity.Curso;
import com.duoc.cursos.exception.ResourceNotFoundException;
import com.duoc.cursos.repository.CursoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        return cursoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CursoResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public CursoResponse crear(CursoRequest request) {
        Curso curso = Curso.builder()
                .nombre(request.getNombre().trim())
                .instructor(request.getInstructor().trim())
                .duracionHoras(request.getDuracionHoras())
                .costo(request.getCosto())
                .descripcion(request.getDescripcion())
                .build();
        return toResponse(cursoRepository.save(curso));
    }

    public Curso buscar(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado: " + id));
    }

    private CursoResponse toResponse(Curso curso) {
        return CursoResponse.builder()
                .id(curso.getId())
                .nombre(curso.getNombre())
                .instructor(curso.getInstructor())
                .duracionHoras(curso.getDuracionHoras())
                .costo(curso.getCosto())
                .descripcion(curso.getDescripcion())
                .build();
    }
}
