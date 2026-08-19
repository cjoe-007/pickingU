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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id")
    private Empresa empresa;

    @Column(name = "codigo_barras", nullable = false, length = 64)
    private String codigoBarras;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(name = "peso_gr")
    private BigDecimal pesoGr;

    @Column(name = "alto_cm")
    private BigDecimal altoCm;

    @Column(name = "ancho_cm")
    private BigDecimal anchoCm;

    @Column(name = "largo_cm")
    private BigDecimal largoCm;

    @Column(name = "volumen_cm3")
    private BigDecimal volumenCm3;

    @Column(nullable = false)
    private boolean activo = true;
}
