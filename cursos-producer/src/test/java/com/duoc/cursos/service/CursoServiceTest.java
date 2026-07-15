package com.duoc.cursos.service;

import com.duoc.cursos.dto.CursoRequest;
import com.duoc.cursos.dto.CursoResponse;
import com.duoc.cursos.exception.ResourceNotFoundException;
import com.duoc.cursos.repository.CursoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @InjectMocks
    private CursoService cursoService;

    private com.duoc.cursos.entity.Curso curso;

    @BeforeEach
    void setUp() {
        curso = com.duoc.cursos.entity.Curso.builder()
                .id(1L)
                .nombre("Spring Boot")
                .instructor("Ana")
                .duracionHoras(40)
                .costo(new BigDecimal("100000"))
                .descripcion("Cloud")
                .build();
    }

    @Test
    void listarDevuelveCursos() {
        when(cursoRepository.findAll()).thenReturn(List.of(curso));
        List<CursoResponse> result = cursoService.listar();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombre()).isEqualTo("Spring Boot");
    }

    @Test
    void obtenerExistente() {
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        CursoResponse response = cursoService.obtener(1L);
        assertThat(response.getInstructor()).isEqualTo("Ana");
    }

    @Test
    void obtenerInexistenteLanzaExcepcion() {
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cursoService.obtener(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void crearPersisteCurso() {
        CursoRequest request = new CursoRequest();
        request.setNombre("AWS");
        request.setInstructor("Carlos");
        request.setDuracionHoras(30);
        request.setCosto(new BigDecimal("90000"));
        request.setDescripcion("S3");

        when(cursoRepository.save(any())).thenAnswer(inv -> {
            com.duoc.cursos.entity.Curso c = inv.getArgument(0);
            c.setId(2L);
            return c;
        });

        CursoResponse response = cursoService.crear(request);
        assertThat(response.getId()).isEqualTo(2L);
        assertThat(response.getNombre()).isEqualTo("AWS");
    }
}
