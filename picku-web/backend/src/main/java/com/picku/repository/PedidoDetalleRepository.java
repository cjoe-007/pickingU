package com.picku.repository;

import com.picku.domain.PedidoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Long> {

    /** Conteo de líneas por estado (opcionalmente filtrado por ola). */
    @Query("""
            select d.estadoProducto.codigo, count(d)
            from PedidoDetalle d
            where (:olaId is null or d.pedido.ola.id = :olaId)
            group by d.estadoProducto.codigo
            """)
    List<Object[]> contarPorEstado(@Param("olaId") Long olaId);

    /** Detalles en estado FALTANTE (opcionalmente por ola). */
    @Query("""
            select d from PedidoDetalle d
            where d.estadoProducto.codigo = 'FALTANTE'
              and (:olaId is null or d.pedido.ola.id = :olaId)
            """)
    List<PedidoDetalle> faltantes(@Param("olaId") Long olaId);

    List<PedidoDetalle> findByPedidoOlaId(Long olaId);
}
