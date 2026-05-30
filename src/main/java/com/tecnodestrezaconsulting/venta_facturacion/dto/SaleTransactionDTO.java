package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.models.PaymentMethod;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleTransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SaleTransactionDTO {

    private SaleTransactionType transactionType;

    private PaymentMethod paymentMethod;

    private CurrencyCode currency;

    private BigDecimal amountPaid;

    private String reference;

    private String note;


}
