package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "suppliers")
@Data
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String rif; // Ej: J-12345678-9

    private String email;

    private String phone;

    private String address;

    private String contactPerson;

    private String supplierType; // Ej: Nacional, Internacional, Mayorista, etc.

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL)
    private List<Purchase> purchases;


}
