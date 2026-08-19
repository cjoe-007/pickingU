package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "importacion_pedido")
@Getter
@Setter
public class ImportacionPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id")
    private Empresa empresa;

    @Column(length = 255)
    private String archivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "total_registros", nullable = false)
    private int totalRegistros = 0;

    @Column(name = "total_ok", nullable = false)
    private int totalOk = 0;

    @Column(name = "total_error", nullable = false)
    private int totalError = 0;

    @Column(nullable = false, length = 15)
    private String estado = "PROCESADO";

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;
}
