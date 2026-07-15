package com.duoc.cursos.repository;

import com.duoc.cursos.entity.ResumenCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResumenCompraRepository extends JpaRepository<ResumenCompra, Long> {
    Optional<ResumenCompra> findByNumeroResumen(Long numeroResumen);
    boolean existsByNumeroResumen(Long numeroResumen);
}
