package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "caja")
@Getter
@Setter
public class Caja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id")
    private Empresa empresa;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(name = "largo_cm", nullable = false)
    private BigDecimal largoCm;

    @Column(name = "ancho_cm", nullable = false)
    private BigDecimal anchoCm;

    @Column(name = "alto_cm", nullable = false)
    private BigDecimal altoCm;

    @Column(name = "volumen_cm3", nullable = false)
    private BigDecimal volumenCm3;

    @Column(nullable = false)
    private boolean activo = true;
}
