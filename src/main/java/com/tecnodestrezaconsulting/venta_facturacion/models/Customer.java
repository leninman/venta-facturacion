package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String identificationNumber; // RIF, CI, etc.

    private String phone;

    private String email;

    private String address;

    //private Boolean active = true;
    @Column(columnDefinition = "BIT(1)")
    private Boolean active;
}
