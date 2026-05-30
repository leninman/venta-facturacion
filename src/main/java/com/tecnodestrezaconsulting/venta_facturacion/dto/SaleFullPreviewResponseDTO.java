package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SaleFullPreviewResponseDTO {

    private BigDecimal subtotal;
    private BigDecimal discountTotal;
    private BigDecimal net;

    private BigDecimal tax;
    private BigDecimal igtf;

    private BigDecimal total;

    private BigDecimal paid;
    private BigDecimal remaining;

    private Boolean fullyPaid;
    private Boolean valid;
}