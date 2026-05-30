package com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos;

import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ExchangeRateResponseDTO {

    private CurrencyCode currencyCode;

    private String currencyDescription;

    private BigDecimal rate;
}