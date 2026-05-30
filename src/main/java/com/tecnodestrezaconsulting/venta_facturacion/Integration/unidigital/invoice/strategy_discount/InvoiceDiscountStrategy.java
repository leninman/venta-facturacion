package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.strategy_discount;



import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface InvoiceDiscountStrategy {

    BigDecimal calculateDiscount(
            List<SaleItem> items,
            InvoiceRequestContext context
    );

    BigDecimal calculateUnitDiscount(
            SaleItem item,
            InvoiceRequestContext context,
            Integer index
    );
}
