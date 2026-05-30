package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.models.StockStatus;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalePreviewResponseDTO {

    private String currency;

    private BigDecimal subtotal;
    private BigDecimal discountTotal;
    private BigDecimal net;
    private BigDecimal tax;
    private BigDecimal total;

    private StockStatus stockStatus;

    private BigDecimal exchangeRate;
}
