package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SaleReturnItemDTO {
    private Long productId;
    private Long variantId;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
}
