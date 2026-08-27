package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** Pedido = una factura (única por sede). El pickeador se fija al escanearla (F4). */
@Entity
@Table(name = "pedido")
@Getter
@Setter
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ola_id", nullable = false)
    private Ola ola;

    @Column(name = "numero_factura", nullable = false, length = 60)
    private String numeroFactura;

    @Column(length = 150)
    private String cliente;

    /** Caja calculada (producto tipo EMPAQUE); null si ninguna alcanza. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "caja_producto_id")
    private Producto caja;

    @Column(name = "volumen_total_cm3", precision = 14, scale = 2)
    private BigDecimal volumenTotalCm3;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pickeador_id")
    private Usuario pickeador;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PedidoDetalle> detalles = new ArrayList<>();
}
