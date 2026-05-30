package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.strategy_discount;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;





    /*@Override
    public BigDecimal calculateDiscount(List<SaleItem> items, InvoiceRequestContext context) {

        return context.getItemDiscountsByIndex()
                .values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal calculateUnitDiscount(SaleItem item, InvoiceRequestContext context) {

        if (context.getItemDiscountsByIndex() == null) {
            return BigDecimal.ZERO;
        }

        Integer index = item.getLineNumber(); // o posición en lista


        return context.getItemDiscountsByIndex()
                .getOrDefault(index, BigDecimal.ZERO);
    }
}*/

    @Component
    public class ItemDiscountStrategy implements InvoiceDiscountStrategy {

        @Override
        public BigDecimal calculateDiscount(
                List<SaleItem> items,
                InvoiceRequestContext context
        ) {

            if (context == null || context.getItemDiscountsByIndex() == null) {
                return BigDecimal.ZERO;
            }

            BigDecimal total = BigDecimal.ZERO;

            for (int i = 0; i < items.size(); i++) {
                BigDecimal discount =
                        context.getItemDiscountsByIndex()
                                .getOrDefault(i, BigDecimal.ZERO);

                total = total.add(discount);
            }

            return total;
        }

        @Override
        public BigDecimal calculateUnitDiscount(
                SaleItem item,
                InvoiceRequestContext context,
                Integer index
        ) {

            if (context == null || context.getItemDiscountsByIndex() == null) {
                return BigDecimal.ZERO;
            }

            return context.getItemDiscountsByIndex()
                    .getOrDefault(index, BigDecimal.ZERO);
        }
    }
