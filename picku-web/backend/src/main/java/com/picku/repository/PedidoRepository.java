package com.picku.repository;

import com.picku.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByNumeroOrden(String numeroOrden);

    List<Pedido> findByOlaIsNull();

    List<Pedido> findByOlaId(Long olaId);

    /** Órdenes listas para empacar: completadas o parciales y aún sin empacar. */
    List<Pedido> findByEstadoInAndEmpacadoEnIsNull(List<String> estados);
}
