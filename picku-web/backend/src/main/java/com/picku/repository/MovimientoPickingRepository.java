package com.picku.repository;

import com.picku.domain.MovimientoPicking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovimientoPickingRepository extends JpaRepository<MovimientoPicking, Long> {

    /** Productividad: por pesador, nº de movimientos y unidades sacadas. */
    @Query("""
            select m.usuario.nombreCompleto, count(m), coalesce(sum(m.cantidad), 0)
            from MovimientoPicking m
            group by m.usuario.nombreCompleto
            order by count(m) desc
            """)
    List<Object[]> productividadPorPesador();
}
