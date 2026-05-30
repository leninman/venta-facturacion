package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.dto.UniDigitalSeriesDto;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.dto.UniDigitalTemplateDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "unidigital_session")
@Getter
@Setter
public class UniDigitalSession {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userName;

    @Column(length = 2000)
    private String accessToken;

    //private OffsetDateTime expiresAt;
    private LocalDateTime expiresAt;

    @Transient
    private List<UniDigitalSeriesDto> series;

    @Transient
    private List<UniDigitalTemplateDto> templates;

    private String environment;

    //private OffsetDateTime createdAt;
    private LocalDateTime createdAt;
}