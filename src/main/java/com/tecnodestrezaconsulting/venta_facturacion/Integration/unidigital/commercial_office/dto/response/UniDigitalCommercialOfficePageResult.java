package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class UniDigitalCommercialOfficePageResult {

    private Integer number;

    private BigDecimal totalPages;

    private Integer pageSize;

    private Integer totalCount;

    private List<Object> filters;

    private List<Object> orders;

    private List<UniDigitalCommercialOfficeDto> result;
}
