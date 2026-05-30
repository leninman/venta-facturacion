package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.orchestrator;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.Interface.UniDigitalInvoiceBuilder;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.builder.UniDigitalInvoiceBuilderResolver;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniDigitalInvoiceOrchestrator {

    private final UniDigitalInvoiceBuilderResolver resolver;

    public UniDigitalInvoiceRequest buildInvoice(
            Sale sale,
            InvoiceRequestContext context
    ) {

        UniDigitalInvoiceBuilder builder =
                resolver.resolve(context);

        return builder.build(sale, context);
    }
}
