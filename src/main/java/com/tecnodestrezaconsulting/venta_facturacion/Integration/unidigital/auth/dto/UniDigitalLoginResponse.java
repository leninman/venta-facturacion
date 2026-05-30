package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.dto;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UniDigitalLoginResponse {

    private String userName;

    private String accessToken;

    private String refreshToken;

    /*private OffsetDateTime createdAt;

    private OffsetDateTime expiresAt;*/

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private List<UniDigitalSeriesDto> series;

    private List<UniDigitalTemplateDto> templates;

    private List<String> information;

    private String environment;

}