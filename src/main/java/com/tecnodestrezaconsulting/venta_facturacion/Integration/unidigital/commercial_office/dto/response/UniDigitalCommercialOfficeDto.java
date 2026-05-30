package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.dto.response;



import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class UniDigitalCommercialOfficeDto {

    private Long id;

    private String strongId;

    private String name;

    private String address;

    private String municipality;

    private String state;

    private LocalDateTime created;

    private String createdBy;
}
