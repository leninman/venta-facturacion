package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class PurchaseReturnDTO {


    private Long originalPurchaseId;

    private String number; //NÚMERO NOTA DE CREDITO

    private String note;

    @Enumerated(EnumType.STRING)
    private InventorySubtype status;

    private LocalDate date;

    private String reason;

    private String reference;

    private List<PurchaseReturnItemDTO> items;

    private CreditNoteDTO creditNote;


}
