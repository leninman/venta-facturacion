

package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ApplyPenaltyDiscountDTO {

    private Long penaltyId;

    private BigDecimal discountAmount;

    private String note;
}