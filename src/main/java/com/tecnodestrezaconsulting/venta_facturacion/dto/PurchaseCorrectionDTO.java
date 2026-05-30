package com.tecnodestrezaconsulting.venta_facturacion.dto;


import com.tecnodestrezaconsulting.venta_facturacion.models.AdjustmentType;
import lombok.Data;

@Data
public class PurchaseCorrectionDTO {

    private Long purchaseInvoiceId; // ID de la factura de compra a corregir

    private AdjustmentType type; // CREDIT o DEBIT

    private CreditNoteDTO creditNote; // Detalles de la nota de crédito (si aplica)

    private DebitNoteDTO debitNote; // Detalles de la nota de débito (si aplica)
}
