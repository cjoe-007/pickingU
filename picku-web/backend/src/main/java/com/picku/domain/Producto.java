package com.picku.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Producto por empresa. Las cajas son productos {@code tipo=EMPAQUE} (con peso
 * y dimensiones que definen su capacidad).
 */
@Entity
@Table(name = "producto")
@Getter
@Setter
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(name = "codigo_barras", nullable = false, length = 60)
    private String codigoBarras;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoProducto tipo = TipoProducto.PRODUCTO;

    @Column(name = "peso_gr")
    private Integer pesoGr;

    @Column(name = "alto_cm", precision = 10, scale = 2)
    private BigDecimal altoCm;

    @Column(name = "ancho_cm", precision = 10, scale = 2)
    private BigDecimal anchoCm;

    @Column(name = "largo_cm", precision = 10, scale = 2)
    private BigDecimal largoCm;

    @Column(name = "volumen_cm3", precision = 14, scale = 2)
    private BigDecimal volumenCm3;

    @Column(nullable = false)
    private boolean activo = true;

    /** true: el pickeador puede pickearlo; false: no se pickea. */
    @Column(nullable = false)
    private boolean pickeable = true;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    /** Recalcula el volumen (cm³) a partir de las dimensiones; null si falta alguna. */
    public void recalcularVolumen() {
        if (altoCm != null && anchoCm != null && largoCm != null) {
            volumenCm3 = altoCm.multiply(anchoCm).multiply(largoCm);
        } else {
            volumenCm3 = null;
        }
    }
}
