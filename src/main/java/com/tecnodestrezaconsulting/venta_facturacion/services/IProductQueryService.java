package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.ProductResponseDto;

import java.util.List;

public interface IProductQueryService {

    List<ProductResponseDto> searchProducts(Long id, String keyword);
}
