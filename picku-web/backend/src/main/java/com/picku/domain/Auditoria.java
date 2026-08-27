package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

/** Registro de trazabilidad (columnas planas para lectura rápida, sin joins). */
@Entity
@Table(name = "auditoria")
@Getter
@Setter
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(name = "sede_id")
    private Long sedeId;

    @Column(name = "linea_id")
    private Long lineaId;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "usuario_nombre", length = 120)
    private String usuarioNombre;

    @Column(length = 20)
    private String rol;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime fecha;

    @Column(name = "pedido_id")
    private Long pedidoId;

    @Column(name = "numero_factura", length = 60)
    private String numeroFactura;

    @Column(nullable = false, length = 30)
    private String accion;

    @Column(name = "estado_anterior", length = 12)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", length = 12)
    private String estadoNuevo;

    @Column(length = 120)
    private String pickeador;

    @Column(length = 120)
    private String pesador;

    @Column(columnDefinition = "text")
    private String faltantes;

    private Integer peso;

    @Column(length = 40)
    private String resultado;
}
