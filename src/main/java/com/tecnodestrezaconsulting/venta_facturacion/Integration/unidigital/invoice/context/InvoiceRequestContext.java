package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.InvoiceMode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import lombok.Builder;
import lombok.Getter;


import java.math.BigDecimal;
import java.util.Map;

@Builder
@Getter
public class InvoiceRequestContext {

    private CurrencyCode currencyCode;

    private InvoiceMode mode;

    private boolean applyIgtf;

    private BigDecimal igtfBaseAmount;

    private BigDecimal globalDiscount;

    private Map<Integer, BigDecimal> itemDiscountsByIndex;
}