package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.util.List;

@Data
public class SaleAdditionalChargeDTO {
    private DebitNoteDTO debitNote;
    private List<InventoryExitDTO> inventoryMovements;
}
