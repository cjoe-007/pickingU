package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Traza de acciones. Columnas de referencia (pedido/pickeador/pesador) como ids planos. */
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

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(length = 20)
    private String rol;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime fecha;

    @Column(name = "pedido_id")
    private Long pedidoId;

    @Column(nullable = false, length = 60)
    private String accion;

    @Column(name = "estado_anterior", length = 20)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", length = 20)
    private String estadoNuevo;

    @Column(name = "pickeador_id")
    private Long pickeadorId;

    @Column(name = "pesador_id")
    private Long pesadorId;

    @Column(columnDefinition = "text")
    private String faltantes;

    @Column
    private BigDecimal peso;

    @Column(name = "resultado_validacion", length = 20)
    private String resultadoValidacion;
}
