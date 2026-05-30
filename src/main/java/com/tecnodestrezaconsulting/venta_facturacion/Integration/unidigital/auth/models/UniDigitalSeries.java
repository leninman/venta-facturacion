package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "unidigital_series")
@Getter
@Setter
public class UniDigitalSeries {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String strongId;

    private String mailTemplateFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private UniDigitalSession session;
}
