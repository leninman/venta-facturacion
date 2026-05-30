package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.strategy_discount;



import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class GlobalDiscountStrategy implements InvoiceDiscountStrategy {

    @Override
    public BigDecimal calculateDiscount(
            List<SaleItem> items,
            InvoiceRequestContext context
    ) {
        if (context == null || context.getGlobalDiscount() == null) {
            return BigDecimal.ZERO;
        }

        return context.getGlobalDiscount();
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
