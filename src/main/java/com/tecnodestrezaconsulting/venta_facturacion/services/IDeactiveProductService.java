package com.tecnodestrezaconsulting.venta_facturacion.services;

public interface IDeactiveProductService {

    public void deactivateProduct(Long productId, String reason, String username);
}
