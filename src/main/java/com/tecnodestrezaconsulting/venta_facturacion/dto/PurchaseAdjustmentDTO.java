package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.util.List;

@Data
public class PurchaseAdjustmentDTO {
    private DebitNoteDTO debitNote;
    private List<InventoryEntryDTO> inventoryEntries;
}