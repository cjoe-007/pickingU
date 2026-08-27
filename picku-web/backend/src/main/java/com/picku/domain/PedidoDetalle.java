package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Línea de un pedido: producto, cantidad solicitada y avance de picking. */
@Entity
@Table(name = "pedido_detalle")
@Getter
@Setter
public class PedidoDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "cantidad_pickeada", nullable = false)
    private Integer cantidadPickeada = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoDetalle estado = EstadoDetalle.PENDIENTE;
}
