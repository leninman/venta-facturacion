package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.CreditNoteDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.CreditNote;

public interface ICreditNoteService {

    CreditNote emitSaleCreditNote(CreditNoteDTO dto);
    CreditNote emitPurchaseCreditNote(CreditNoteDTO dto);
}
