package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.models.PaymentMethod;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentTransactionDTO {

    private PaymentMethod paymentMethod;

    private String currency;

    private BigDecimal amountPaid;

    private BigDecimal amountUsd;

    // 🔥 NUEVO
    private BigDecimal amountVes;

    private Boolean isForeignCurrencyCash;
}
