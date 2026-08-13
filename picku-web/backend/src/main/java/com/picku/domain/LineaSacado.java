package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Estación física (2 estantes en U). BASE o ESPEJO (réplica de una BASE). */
@Entity
@Table(name = "linea_sacado")
@Getter
@Setter
public class LineaSacado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ola_id")
    private Ola ola;

    @Column(nullable = false)
    private int numero;

    @Column(nullable = false, length = 10)
    private String tipo = "BASE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linea_origen_id")
    private LineaSacado lineaOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pesador_id")
    private Usuario pesador;

    @Column(nullable = false, length = 15)
    private String estado = "HABILITADA";

    @OneToMany(mappedBy = "lineaSacado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PosicionOrden> posiciones = new ArrayList<>();
}
