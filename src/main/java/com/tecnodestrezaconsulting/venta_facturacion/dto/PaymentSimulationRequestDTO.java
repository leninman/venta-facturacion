package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PaymentSimulationRequestDTO {

    private BigDecimal total;

    private List<PaymentTransactionDTO> transactions;
}