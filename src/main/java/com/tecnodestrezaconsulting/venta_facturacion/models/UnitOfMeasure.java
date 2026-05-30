package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "units_of_measure")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UnitOfMeasure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // Ej: "Unidad", "Caja", "Metro"

    @Column(name = "abbreviation", nullable = false)
    private String abbreviation; // Ej: "UND", "CJ", "M"

    @Column(name = "conversion_factor")
    private BigDecimal conversionFactor = BigDecimal.ONE; // A unidad base
}