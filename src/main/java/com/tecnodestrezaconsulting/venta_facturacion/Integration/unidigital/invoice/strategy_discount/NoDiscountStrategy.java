package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.strategy_discount;



import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class NoDiscountStrategy implements InvoiceDiscountStrategy {

    @Override
    public BigDecimal calculateDiscount(
            List<SaleItem> items,
            InvoiceRequestContext context
    ) {
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculateUnitDiscount(
            SaleItem item,
            InvoiceRequestContext context,
            Integer index
    ) {
        return BigDecimal.ZERO;
    }
}