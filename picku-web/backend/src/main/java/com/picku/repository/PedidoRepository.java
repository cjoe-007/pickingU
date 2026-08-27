package com.picku.repository;

import com.picku.domain.EstadoPedido;
import com.picku.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByOlaIdOrderByNumeroFactura(Long olaId);

    List<Pedido> findBySedeIdAndEstadoOrderByCreadoEnDesc(Long sedeId, EstadoPedido estado);

    List<Pedido> findBySedeIdOrderByCreadoEnDesc(Long sedeId);

    Optional<Pedido> findByIdAndSedeId(Long id, Long sedeId);

    Optional<Pedido> findBySedeIdAndNumeroFactura(Long sedeId, String numeroFactura);

    boolean existsBySedeIdAndNumeroFactura(Long sedeId, String numeroFactura);

    long countByOlaId(Long olaId);
}
