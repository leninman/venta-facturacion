package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;


@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
        "result",
        "information",
        "success",
        "hasErrors"
})
public class UniDigitalInvoiceResponse {

    private String result;

    private List<String> information;

    private List<String> success;

    private Boolean hasErrors;
}