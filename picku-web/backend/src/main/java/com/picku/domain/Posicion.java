package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Posición dentro de una línea BASE. Los espejos la comparten por herencia. */
@Entity
@Table(name = "posicion")
@Getter
@Setter
public class Posicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "linea_id", nullable = false)
    private Linea linea;

    @Column(nullable = false)
    private Integer numero;
}
