package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalePreviewItemDTO {

    private Long productId;
    private Long variantId;

    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal discount;
    private String currency;
    private String paymentMethod;
}
