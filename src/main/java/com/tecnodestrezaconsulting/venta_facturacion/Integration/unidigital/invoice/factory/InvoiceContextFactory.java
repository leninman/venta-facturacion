package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.factory;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.InvoiceMode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import com.tecnodestrezaconsulting.venta_facturacion.services.TransactionSummary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvoiceContextFactory {

    public InvoiceRequestContext fromSale(
            Sale sale,
            TransactionSummary summary
    ) {

        return InvoiceRequestContext.builder()
                .mode(determineMode(sale))
                .currencyCode(determineCurrency(sale))

                // =========================
                // IGTF CORRECTO (NO HARDCODE)
                // =========================
                .applyIgtf(summary.igtfBaseTotal().compareTo(BigDecimal.ZERO) > 0)
                .igtfBaseAmount(summary.igtfBaseTotal())

                // =========================
                // DISCOUNTS
                // =========================
                .globalDiscount(sale.getTotalDiscount())
                .itemDiscountsByIndex(buildDiscountMap(sale))

                .build();
    }

    // =========================
    // MODE FIXED
    // =========================
    private InvoiceMode determineMode(Sale sale) {

        boolean hasItemDiscount = sale.getItems()
                .stream()
                .anyMatch(i ->
                        i.getDiscount() != null &&
                                i.getDiscount().compareTo(BigDecimal.ZERO) > 0
                );

        boolean hasGlobalDiscount =
                sale.getTotalDiscount() != null &&
                        sale.getTotalDiscount().compareTo(BigDecimal.ZERO) > 0;

        if (hasItemDiscount) {
            return InvoiceMode.ITEM_DISCOUNT;
        }

        if (hasGlobalDiscount) {
            return InvoiceMode.GLOBAL_DISCOUNT;
        }

        return InvoiceMode.NO_DISCOUNT;
    }

    private CurrencyCode determineCurrency(Sale sale) {
        return sale.getCurrency();
    }

    private Map<Integer, BigDecimal> buildDiscountMap(Sale sale) {

        Map<Integer, BigDecimal> map = new HashMap<>();

        List<SaleItem> items = sale.getItems();

        for (int i = 0; i < items.size(); i++) {
            BigDecimal discount = items.get(i).getDiscount();
            map.put(i, discount != null ? discount : BigDecimal.ZERO);
        }

        return map;
    }
}