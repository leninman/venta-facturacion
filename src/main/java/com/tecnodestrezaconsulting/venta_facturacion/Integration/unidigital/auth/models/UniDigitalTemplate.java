package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "unidigital_template")
@Getter
@Setter
public class UniDigitalTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private String created;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private UniDigitalSession session;
}
