package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DebitNoteItemDTO {
    private Long variantId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal tax;
}