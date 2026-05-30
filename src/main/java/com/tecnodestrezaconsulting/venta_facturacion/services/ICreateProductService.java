package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.CreateProductRequestDto;
import com.tecnodestrezaconsulting.venta_facturacion.models.Product;

public interface ICreateProductService {

    Product createProductWithVariantsOrBase(CreateProductRequestDto dto);

}
