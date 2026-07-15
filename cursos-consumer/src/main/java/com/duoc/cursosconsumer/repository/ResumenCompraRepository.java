package com.duoc.cursosconsumer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duoc.cursosconsumer.entity.ResumenCompra;

public interface ResumenCompraRepository extends JpaRepository<ResumenCompra, Long> {
	boolean existsByNumeroResumen(Long numeroResumen);
	Optional<ResumenCompra> findByNumeroResumen(Long numeroResumen);
}
