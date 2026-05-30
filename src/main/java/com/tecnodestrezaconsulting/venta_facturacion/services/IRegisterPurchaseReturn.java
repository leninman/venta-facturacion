package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.PurchaseReturnDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.PurchaseReturn;

public interface IRegisterPurchaseReturn {

    public PurchaseReturn registerPurchaseReturn(PurchaseReturnDTO returnDTO);
}
