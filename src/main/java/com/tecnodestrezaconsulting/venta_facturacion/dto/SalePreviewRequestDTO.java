package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.util.List;

@Data
public class SalePreviewRequestDTO {

    private Long customerId;
    private String currency;

    private List<SalePreviewItemDTO> items;
}
