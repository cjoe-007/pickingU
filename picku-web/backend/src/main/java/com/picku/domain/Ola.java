package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ola")
@Getter
@Setter
public class Ola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 20)
    private String metodo = "CART";

    @Column(nullable = false, length = 15)
    private String estado = "BORRADOR";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matriculador_id")
    private Usuario matriculador;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @OneToMany(mappedBy = "ola", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LineaSacado> lineas = new ArrayList<>();
}
