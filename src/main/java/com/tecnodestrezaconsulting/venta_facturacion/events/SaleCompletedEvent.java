package com.tecnodestrezaconsulting.venta_facturacion.events;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;

public record SaleCompletedEvent(
        Long saleId,
        boolean hasUsdTransaction,
        InvoiceRequestContext context
) {}