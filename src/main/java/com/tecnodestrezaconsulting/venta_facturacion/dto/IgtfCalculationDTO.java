package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class IgtfCalculationDTO {

    private BigDecimal base;
    private BigDecimal rate;
    private BigDecimal amount;
}