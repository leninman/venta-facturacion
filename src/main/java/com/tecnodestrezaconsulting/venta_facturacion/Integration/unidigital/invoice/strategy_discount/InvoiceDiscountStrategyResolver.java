package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.strategy_discount;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import org.springframework.stereotype.Component;

/*@Component
public class InvoiceDiscountStrategyResolver {

    private final NoDiscountStrategy noDiscountStrategy;
    private final GlobalDiscountStrategy globalDiscountStrategy;
    private final ItemDiscountStrategy itemDiscountStrategy;

    public InvoiceDiscountStrategyResolver(
            NoDiscountStrategy noDiscountStrategy,
            GlobalDiscountStrategy globalDiscountStrategy,
            ItemDiscountStrategy itemDiscountStrategy
    ) {
        this.noDiscountStrategy = noDiscountStrategy;
        this.globalDiscountStrategy = globalDiscountStrategy;
        this.itemDiscountStrategy = itemDiscountStrategy;
    }

    public InvoiceDiscountStrategy resolve(InvoiceRequestContext context) {
        if (context == null || context.getDiscountMode() == null) {
            return noDiscountStrategy;
        }

        return switch (context.getDiscountMode()) {
            case NONE -> noDiscountStrategy;
            case GLOBAL -> globalDiscountStrategy;
            case ITEM -> itemDiscountStrategy;
        };
    }
}*/



import java.math.BigDecimal;



/*@Component
public class InvoiceDiscountStrategyResolver {

    private final NoDiscountStrategy noDiscountStrategy;
    private final GlobalDiscountStrategy globalDiscountStrategy;
    private final ItemDiscountStrategy itemDiscountStrategy;

    public InvoiceDiscountStrategyResolver(
            NoDiscountStrategy noDiscountStrategy,
            GlobalDiscountStrategy globalDiscountStrategy,
            ItemDiscountStrategy itemDiscountStrategy
    ) {
        this.noDiscountStrategy = noDiscountStrategy;
        this.globalDiscountStrategy = globalDiscountStrategy;
        this.itemDiscountStrategy = itemDiscountStrategy;
    }

    public InvoiceDiscountStrategy resolve(InvoiceRequestContext context) {

        if (context == null) {
            return noDiscountStrategy;
        }

        // 🔥 PRIORIDAD 1: descuentos por ítem (tienen prioridad absoluta)
        if (context.getItemDiscountsByIndex() != null
                && !context.getItemDiscountsByIndex().isEmpty()) {
            return itemDiscountStrategy;
        }

        // 🔥 PRIORIDAD 2: descuento global
        if (context.getGlobalDiscount() != null
                && context.getGlobalDiscount().compareTo(BigDecimal.ZERO) > 0) {
            return globalDiscountStrategy;
        }

        // 🔥 DEFAULT
        return noDiscountStrategy;
    }
}*/

@Component
public class InvoiceDiscountStrategyResolver {

    private final NoDiscountStrategy noDiscountStrategy;
    private final GlobalDiscountStrategy globalDiscountStrategy;
    private final ItemDiscountStrategy itemDiscountStrategy;

    public InvoiceDiscountStrategyResolver(
            NoDiscountStrategy noDiscountStrategy,
            GlobalDiscountStrategy globalDiscountStrategy,
            ItemDiscountStrategy itemDiscountStrategy
    ) {
        this.noDiscountStrategy = noDiscountStrategy;
        this.globalDiscountStrategy = globalDiscountStrategy;
        this.itemDiscountStrategy = itemDiscountStrategy;
    }

    public InvoiceDiscountStrategy resolve(InvoiceRequestContext context) {

        if (context == null || context.getMode() == null) {
            return noDiscountStrategy;
        }


        return switch (context.getMode()) {

            case ITEM_DISCOUNT -> itemDiscountStrategy;

            case GLOBAL_DISCOUNT -> globalDiscountStrategy;

            case NO_DISCOUNT -> noDiscountStrategy;
        };
    }
}