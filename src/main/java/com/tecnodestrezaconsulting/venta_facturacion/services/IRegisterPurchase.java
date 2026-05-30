package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.PurchaseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;

public interface IRegisterPurchase {
    public void registerPurchase(PurchaseDTO purchaseDTO, InventorySubtype inventorySubtype);
}
