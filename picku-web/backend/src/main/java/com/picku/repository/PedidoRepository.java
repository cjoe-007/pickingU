package com.picku.repository;

import com.picku.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByEmpresaIdOrderByCreadoEnDesc(Long empresaId);

    Optional<Pedido> findByIdAndEmpresaId(Long id, Long empresaId);

    Optional<Pedido> findByEmpresaIdAndNumeroFactura(Long empresaId, String numeroFactura);

    List<Pedido> findByEmpresaIdAndEstadoOrderByCreadoEnDesc(Long empresaId, String estado);

    List<Pedido> findByEmpresaIdAndEstadoInOrderByCreadoEnDesc(Long empresaId, List<String> estados);
}
