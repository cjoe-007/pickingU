package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ola")
@Getter
@Setter
public class Ola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id")
    private Empresa empresa;

    @Column(nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 15)
    private String estado = "BORRADOR";

    @Column(name = "margen_desequilibrio", nullable = false)
    private int margenDesequilibrio = 10;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matriculador_id")
    private Usuario matriculador;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    /** Pickeadores activos de la ola. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "ola_pickeador",
            joinColumns = @JoinColumn(name = "ola_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    private Set<Usuario> pickeadores = new HashSet<>();
}
