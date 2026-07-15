package com.duoc.cursos.repository;

import com.duoc.cursos.entity.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {
    Optional<Inscripcion> findByNumeroResumen(Long numeroResumen);
}
