package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
@Getter
@Setter
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_orden", nullable = false, unique = true, length = 40)
    private String numeroOrden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "importacion_id")
    private ImportacionPedido importacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ola_id")
    private Ola ola;

    @Column(nullable = false, length = 15)
    private String estado = "PENDIENTE";

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    // ----- Empaque (cierre) -----
    @Column(name = "peso_kg")
    private BigDecimal pesoKg;

    @Column(name = "bultos")
    private Integer bultos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empacador_id")
    private Usuario empacador;

    @Column(name = "empacado_en")
    private OffsetDateTime empacadoEn;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoDetalle> detalles = new ArrayList<>();
}
