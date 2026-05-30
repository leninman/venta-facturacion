package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SaleReturnDTO {
    private Long saleId;
    private Long customerId;
    private String reference;
    private LocalDate date;
    private List<SaleReturnItemDTO> items;
    private CreditNoteDTO creditNote;

    // Getters y setters
}

