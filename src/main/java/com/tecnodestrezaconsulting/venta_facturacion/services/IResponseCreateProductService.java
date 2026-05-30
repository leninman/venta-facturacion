package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.ProductResponseDto;

public interface IResponseCreateProductService {

    ProductResponseDto getProductWithVariants(Long idProduct);
}
