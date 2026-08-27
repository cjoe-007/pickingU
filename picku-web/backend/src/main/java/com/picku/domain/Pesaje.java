package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

/** Pesaje de un pedido: peso esperado (incluye la caja) vs peso real. */
@Entity
@Table(name = "pesaje")
@Getter
@Setter
public class Pesaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private Pedido pedido;

    @Column(name = "peso_esperado_gr", nullable = false)
    private Integer pesoEsperadoGr;

    @Column(name = "peso_real_gr", nullable = false)
    private Integer pesoRealGr;

    @Column(nullable = false, length = 12)
    private String resultado;     // OK | DIFERENCIA

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pesador_id")
    private Usuario pesador;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;
}
