package com.tecnodestrezaconsulting.venta_facturacion.dto;

import jdk.jfr.DataAmount;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PurchaseReturnItemDTO {

    private Long productId;

    private Long variantId; // puede ser null si no aplica

    private BigDecimal quantity;

    private BigDecimal unitCost;

    private Long unitOfMeasureId;

    private String note;
}
