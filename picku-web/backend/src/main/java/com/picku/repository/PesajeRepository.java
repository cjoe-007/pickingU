package com.picku.repository;

import com.picku.domain.Pesaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PesajeRepository extends JpaRepository<Pesaje, Long> {

    Optional<Pesaje> findByPedidoId(Long pedidoId);
}
