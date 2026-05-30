package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "inventory_reason")
@Data
public class InventoryReason {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String description;
}
