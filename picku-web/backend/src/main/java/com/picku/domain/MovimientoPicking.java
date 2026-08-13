package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Traza de cada saque; base de la reportería. */
@Entity
@Table(name = "movimiento_picking")
@Getter
@Setter
public class MovimientoPicking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_detalle_id")
    private PedidoDetalle pedidoDetalle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "linea_sacado_id")
    private LineaSacado lineaSacado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posicion_orden_id")
    private PosicionOrden posicionOrden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private BigDecimal cantidad;

    @Column(name = "peso_esperado_gr")
    private BigDecimal pesoEsperadoGr;

    @Column(name = "peso_fisico_gr")
    private BigDecimal pesoFisicoGr;

    @Column(name = "resultado_peso", length = 15)
    private String resultadoPeso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estado_resultante_id")
    private EstadoProducto estadoResultante;

    @Column(length = 255)
    private String observacion;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;
}
