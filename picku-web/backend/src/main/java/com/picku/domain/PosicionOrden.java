package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Matriculación: casillero (numero_posicion) de una estación = una orden. */
@Entity
@Table(name = "posicion_orden")
@Getter
@Setter
public class PosicionOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "linea_sacado_id")
    private LineaSacado lineaSacado;

    @Column(name = "numero_posicion", nullable = false)
    private int numeroPosicion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;
}
