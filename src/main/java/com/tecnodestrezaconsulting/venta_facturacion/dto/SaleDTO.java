package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.models.PaymentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


import java.math.BigDecimal;
import java.util.List;

@Data
public class SaleDTO {

    private Long id;

    //@NotBlank(message = "El número de factura no puede estar vacío")
    private String invoiceNumber;

    @NotNull(message = "El cliente es obligatorio")
    private Long customerId;

    @NotNull(message = "El tipo de pago es obligatorio")
    private PaymentType saleType;

    @NotBlank(message = "La referencia no puede estar vacía")
    private String reference;

    @NotBlank(message = "La nota no puede estar vacía")
    private String note;

    @NotEmpty(message = "Debe incluir al menos un item en la venta")
    private List<@Valid SaleItemDTO> items;

    //@NotBlank(message = "El código de reserva puede estar vacío si es venta directa")
    private String reservationCode;

    // 🟡 SOLO PARA CRÉDITO
    private BigDecimal interestRate;

    private Integer installmentsCount;

    private List<SaleTransactionDTO> transactions;

    private CurrencyCode currency;
}

