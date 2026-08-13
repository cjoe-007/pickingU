package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@Getter
@Setter
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(name = "codigo_barras", unique = true, length = 64)
    private String codigoBarras;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Column(name = "unidad_medida", nullable = false, length = 15)
    private String unidadMedida = "UND";

    @Column(name = "peso_unitario_gr")
    private BigDecimal pesoUnitarioGr;

    @Column(name = "largo_mm")
    private BigDecimal largoMm;

    @Column(name = "ancho_mm")
    private BigDecimal anchoMm;

    @Column(name = "alto_mm")
    private BigDecimal altoMm;

    /** Cuántas unidades caben en una gaveta (capacidad física). Null = sin definir. */
    @Column(name = "unidades_por_gaveta")
    private Integer unidadesPorGaveta;

    @Column(nullable = false)
    private boolean activo = true;
}
