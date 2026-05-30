package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class VariantStockResponse {
    public BigDecimal available;
    public BigDecimal reserved;

    public VariantStockResponse(BigDecimal available, BigDecimal reserved) {
        this.available = available;
        this.reserved = reserved;
    }
}
