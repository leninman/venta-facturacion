package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RegisterPaymentDTO {

    private Long saleId;

    private BigDecimal amount;

    private String reference;

    private String note;
}