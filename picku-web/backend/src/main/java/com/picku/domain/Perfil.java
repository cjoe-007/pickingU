package com.picku.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Perfil / rol del sistema. Filas sembradas por Flyway (ids fijos):
 * 1=ADMIN, 2=MATRICULADOR, 3=PESADOR.
 */
@Entity
@Table(name = "perfil")
@Getter
@Setter
public class Perfil {

    @Id
    private Short id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 60)
    private String nombre;
}
