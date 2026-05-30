package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreditNoteDTO {
    private Long saleId;
    private Long purchaseId;
    private String reason;
    private LocalDate date;
    private String affectedInvoiceNumber;
    private List<CreditNoteItemDTO> items;

}