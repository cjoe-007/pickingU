package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "pesaje")
@Getter
@Setter
public class Pesaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id")
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @Column(name = "peso_esperado_gr")
    private BigDecimal pesoEsperadoGr;

    @Column(name = "peso_real_gr")
    private BigDecimal pesoRealGr;

    @Column(length = 15)
    private String resultado; // OK / DIFERENCIA

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pesador_id")
    private Usuario pesador;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;
}
