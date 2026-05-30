package com.tecnodestrezaconsulting.venta_facturacion.exceptions;

import java.math.BigDecimal;

public class InsufficientStockException extends RuntimeException {

    private final Long productId;
    private final Long variantId;
    private final BigDecimal requested;
    private final BigDecimal available;

    public InsufficientStockException(Long productId,
                                      Long variantId,
                                      BigDecimal requested,
                                      BigDecimal available) {
        super("INSUFFICIENT_STOCK");
        this.productId = productId;
        this.variantId = variantId;
        this.requested = requested;
        this.available = available;
    }

    public Long getProductId() { return productId; }
    public Long getVariantId() { return variantId; }
    public BigDecimal getRequested() { return requested; }
    public BigDecimal getAvailable() { return available; }
}