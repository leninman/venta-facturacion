package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "electronic_document")
@Getter
@Setter
public class ElectronicDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long saleId;

    private String documentType;

    private String status;

    private String unidigitalUuid;

    private String seriesStrongId;

    private String seriesName;

    @Column(columnDefinition = "LONGTEXT")
    private String requestJson;

    @Column(columnDefinition = "LONGTEXT")
    private String responseJson;

    private Boolean hasErrors;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private LocalDateTime createdAt;

    private LocalDateTime processedAt;
}
