package com.tecnodestrezaconsulting.venta_facturacion.dto;


import lombok.Data;
import java.util.List;

@Data
public class SaleFullPreviewRequestDTO {

    private Long customerId;

    private String currency;

    private List<SaleItemDTO> items;

    private List<PaymentTransactionDTO> transactions;
}
