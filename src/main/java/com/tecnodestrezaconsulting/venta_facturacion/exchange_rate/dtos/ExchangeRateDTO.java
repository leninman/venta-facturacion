package com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos;

import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRateDTO {

    private CurrencyCode currencyCode;

    private String currencyDescription;

    private BigDecimal rate;


}
