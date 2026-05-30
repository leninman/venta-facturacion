package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.builder;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.models.Customer;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Builder
@Getter
public class BaseInvoiceData {

    private UniDigitalInvoiceRequest request;

    private BigDecimal exchangeRate;

    private Customer customer;

    private List<SaleItem> items;
}
