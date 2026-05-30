package com.tecnodestrezaconsulting.venta_facturacion.dto;


import com.tecnodestrezaconsulting.venta_facturacion.models.AdjustmentType;
import lombok.Data;

@Data
public class SaleCorrectionDTO {
    private AdjustmentType type; // CREDIT o DEBIT
    private CreditNoteDTO creditNote;
    private DebitNoteDTO debitNote;
}
