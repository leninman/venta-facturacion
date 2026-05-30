package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;


@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "SerieStrongId",
        "SucursalStrongId",
        "TemplateName",
        "DocumentType",
        "Number",
        "EmissionDateAndTime",
        "PaymentType",
        "Name",
        "FiscalRegistryCode",
        "FiscalRegistry",
        "Address",
        "Phone",
        "EmailTo",
        "Currency",
        "ExemptAmount",
        "TaxBase",
        "Subtotal",
        "Discount",
        "SubtotalPlusDiscount",
        "TaxAmount",
        "TaxPercent",
        "Taxes",
        "Total",
        "GrandTotal",
        "TaxPercentReduced",
        "TaxPercentSumptuary",
        "IGTFBaseAmount",
        "IGTFAmount",
        "IGTFPercentage",
        "ConversionCurrency",
        "ExemptAmountVES",
        "TaxBaseVES",
        "SubtotalVES",
        "DiscountVES",
        "SubtotalPlusDiscountVES",
        "TaxAmountVES",
        "TaxesVES",
        "TotalVES",
        "IGTFBaseAmountVES",
        "IGTFAmountVES",
        "GrandTotalVES",
        "ExchangeRate",
        "Details",

})
public class UniDigitalInvoiceRequest {

    @JsonProperty("SerieStrongId")
    private String serieStrongId;

    @JsonProperty("SucursalStrongId")
    private String sucursalStrongId;

    @JsonProperty("TemplateName")
    private String templateName;

    @JsonProperty("DocumentType")
    private String documentType;

    @JsonProperty("Number")
    private Integer number;

    @JsonProperty("EmissionDateAndTime")
    private String emissionDateAndTime;

    @JsonProperty("PaymentType")
    private String paymentType;

    @JsonProperty("Name")
    private String name;

    @JsonProperty("FiscalRegistryCode")
    private String fiscalRegistryCode;

    @JsonProperty("FiscalRegistry")
    private String fiscalRegistry;

    @JsonProperty("Address")
    private String address;

    @JsonProperty("Phone")
    private String phone;

    @JsonProperty("EmailTo")
    private String emailTo;

    @JsonProperty("Currency")
    private String currency;

    @JsonProperty("ExemptAmount")
    private BigDecimal exemptAmount;

    @JsonProperty("TaxBase")
    private BigDecimal taxBase;

    @JsonProperty("Subtotal")
    private BigDecimal subtotal;

    @JsonProperty("Discount")
    private BigDecimal discount;

    @JsonProperty("SubtotalPlusDiscount")
    private BigDecimal subtotalPlusDiscount;

    @JsonProperty("TaxAmount")
    private BigDecimal taxAmount;

    @JsonProperty("TaxPercent")
    private BigDecimal taxPercent;

    @JsonProperty("Taxes")
    private BigDecimal taxes;

    @JsonProperty("Total")
    private BigDecimal total;

    @JsonProperty("GrandTotal")
    private BigDecimal grandTotal;

    @JsonProperty("TaxPercentReduced")
    private BigDecimal taxPercentReduced;

    @JsonProperty("TaxPercentSumptuary")
    private BigDecimal taxPercentSumptuary;

    @JsonProperty("IGTFBaseAmount")
    private BigDecimal igtfBaseAmount;

    @JsonProperty("IGTFAmount")
    private BigDecimal igtfAmount;

    @JsonProperty("IGTFPercentage")
    private BigDecimal igtfPercentage;

    @JsonProperty("ConversionCurrency")
    private String conversionCurrency;

    @JsonProperty("ExemptAmountVES")
    private BigDecimal exemptAmountVES;

    @JsonProperty("TaxBaseVES")
    private BigDecimal taxBaseVES;

    @JsonProperty("SubtotalVES")
    private BigDecimal subtotalVES;

    @JsonProperty("DiscountVES")
    private BigDecimal discountVES;

    @JsonProperty("SubtotalPlusDiscountVES")
    private BigDecimal subtotalPlusDiscountVES;

    @JsonProperty("TaxAmountVES")
    private BigDecimal taxAmountVES;

    @JsonProperty("TaxesVES")
    private BigDecimal taxesVES;

    @JsonProperty("TotalVES")
    private BigDecimal totalVES;

    @JsonProperty("IGTFBaseAmountVES")
    private BigDecimal igtfBaseAmountVES;

    @JsonProperty("IGTFAmountVES")
    private BigDecimal igtfAmountVES;

    @JsonProperty("GrandTotalVES")
    private BigDecimal grandTotalVES;

    @JsonProperty("ExchangeRate")
    private BigDecimal exchangeRate;

    @JsonProperty("Details")
    private List<UniDigitalInvoiceDetailRequest> details;

}