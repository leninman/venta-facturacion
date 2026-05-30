package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductStockResponse {
    public BigDecimal totalAvailable;
    public BigDecimal totalReserved;

    public ProductStockResponse(BigDecimal totalAvailable, BigDecimal totalReserved) {
        this.totalAvailable = totalAvailable;
        this.totalReserved = totalReserved;
    }
}