package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;

public interface IRegisterSale {

    public SaleDTO registerSale(SaleDTO saleDTO, InventorySubtype inventorySubtype);
}
