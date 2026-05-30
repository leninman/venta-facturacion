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
        "Description",
        "Quantity",
        "UnitPrice",
        "Amount",
        "TaxAmount",
        "TaxPercent",
        "TaxCode",
        "IsExempt",
        "OperationCode",
        "UnitPriceDiscount",
        "Discount",
        "AmountPlusDiscount",
        "TotalAmount",
        "ProductType"
})
public class UniDigitalInvoiceDetailRequest {

    @JsonProperty("Description")
    private String description;

    @JsonProperty("Quantity")
    private BigDecimal quantity;

    @JsonProperty("UnitPrice")
    private BigDecimal unitPrice;

    @JsonProperty("Amount")
    private BigDecimal amount;

    @JsonProperty("TaxAmount")
    private BigDecimal taxAmount;

    @JsonProperty("TaxPercent")
    private BigDecimal taxPercent;

    @JsonProperty("TaxCode")
    private String taxCode;

    @JsonProperty("IsExempt")
    private Boolean isExempt;

    @JsonProperty("OperationCode")
    private String operationCode;

    @JsonProperty("AmountPlusDiscount")
    private BigDecimal amountPlusDiscount;

    @JsonProperty("TotalAmount")
    private BigDecimal totalAmount;

    @JsonProperty("ProductType")
    private Integer productType;

    @JsonProperty("UnitPriceDiscount")
    private BigDecimal unitPriceDiscount;

    @JsonProperty("Discount")
    private BigDecimal discount;


}