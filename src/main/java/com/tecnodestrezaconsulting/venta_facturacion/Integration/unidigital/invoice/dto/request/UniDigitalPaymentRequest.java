package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;


@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "PaymentMethod",
        "Currency",
        "ConversionCurrency",
        "Amount",
        "AmountVES",
        "PaymentDate",
        "ExchangeRate",
        "Description"
})
public class UniDigitalPaymentRequest {

    @JsonProperty("PaymentMethod")
    private String paymentMethod;

    @JsonProperty("Currency")
    private String currency;

    @JsonProperty("ConversionCurrency")
    private String conversionCurrency;

    @JsonProperty("Amount")
    private BigDecimal amount;

    @JsonProperty("AmountVES")
    private BigDecimal amountVES;

    @JsonProperty("PaymentDate")
    private String paymentDate;

    @JsonProperty("ExchangeRate")
    private BigDecimal exchangeRate;

    @JsonProperty("Description")
    private String description;
}
