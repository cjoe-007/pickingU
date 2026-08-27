package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

/**
 * Línea de sacado por sede. La primera (numero=1) es BASE y las demás ESPEJO,
 * idénticas por herencia: posiciones y matrícula viven en la base y los espejos
 * las referencian ({@code lineaBase}). El código de barras codifica empresa+sede+número.
 */
@Entity
@Table(name = "linea")
@Getter
@Setter
public class Linea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    @Column(nullable = false)
    private Integer numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoLinea tipo;

    /** Línea base de la que hereda (null si esta es la base). */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "linea_base_id")
    private Linea lineaBase;

    @Column(name = "codigo_barras", nullable = false, unique = true, length = 60)
    private String codigoBarras;

    @Column(nullable = false)
    private boolean activo = true;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    /** Línea que posee las posiciones/matrícula: la base propia si es espejo. */
    public Linea lineaConLayout() {
        return tipo == TipoLinea.BASE ? this : lineaBase;
    }
}
