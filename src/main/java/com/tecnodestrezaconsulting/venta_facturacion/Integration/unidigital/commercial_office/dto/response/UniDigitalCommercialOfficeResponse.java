package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.dto.response;



import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class UniDigitalCommercialOfficeResponse {

    private UniDigitalCommercialOfficePageResult result;

    private List<String> information;

    private List<String> success;

    private Boolean hasErrors;
}
