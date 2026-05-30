package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.Interface;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.InvoiceMode;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.*;


public interface UniDigitalInvoiceBuilder {

    InvoiceMode supports();

    UniDigitalInvoiceRequest build(
            Sale sale,
            InvoiceRequestContext context
    );
}
