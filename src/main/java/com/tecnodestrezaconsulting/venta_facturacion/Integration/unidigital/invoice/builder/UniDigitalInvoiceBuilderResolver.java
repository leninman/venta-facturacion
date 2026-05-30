package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.builder;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.Interface.UniDigitalInvoiceBuilder;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.InvoiceMode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class UniDigitalInvoiceBuilderResolver {

    private final Map<InvoiceMode, UniDigitalInvoiceBuilder> builders;

    public UniDigitalInvoiceBuilderResolver(
            List<UniDigitalInvoiceBuilder> builderList
    ) {

        this.builders = builderList.stream()
                .collect(Collectors.toMap(
                        UniDigitalInvoiceBuilder::supports,
                        Function.identity()
                ));
    }

    public UniDigitalInvoiceBuilder resolve(
            InvoiceRequestContext context
    ) {

        UniDigitalInvoiceBuilder builder =
                builders.get(context.getMode());

        if (builder == null) {
            throw new IllegalArgumentException(
                    "UNSUPPORTED_INVOICE_MODE"
            );
        }

        return builder;
    }
}
