package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleReturnDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleReturn;

public interface IRegisterSaleReturn {

    public SaleReturn registerSaleReturn(SaleReturnDTO dto);
}
