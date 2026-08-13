package com.picku.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Catálogo de estados por producto (sembrado por Flyway). */
@Entity
@Table(name = "estado_producto")
@Getter
@Setter
public class EstadoProducto {

    public static final short PENDIENTE = 1;
    public static final short PICKEADO = 2;
    public static final short PARCIAL = 3;
    public static final short FALTANTE = 4;
    public static final short ANULADO = 5;

    @Id
    private Short id;

    @Column(nullable = false, unique = true, length = 15)
    private String codigo;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(name = "es_final", nullable = false)
    private boolean esFinal;
}
