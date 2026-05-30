package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.DebitNoteDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.DebitNote;

public interface IDebitNoteService {

    public DebitNote emitSalesDebitNote(DebitNoteDTO dto);
    public void emitPurchaseDebitNote(DebitNoteDTO dto);
}
