package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentDTO {

    private Long saleId;

    private BigDecimal amount;

    private Long installmentId;

    private String reference;
}
