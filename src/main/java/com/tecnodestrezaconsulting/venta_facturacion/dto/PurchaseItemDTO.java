package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PurchaseItemDTO {

    private Long productId;
    private Long variantId; // puede ser null si el producto no tiene variantes
    private BigDecimal quantity;
    private BigDecimal unitCost;
    private String unitOfMeasure; // opcional, si manejas unidad por ítem
    private String note; // opcional, para observaciones
}