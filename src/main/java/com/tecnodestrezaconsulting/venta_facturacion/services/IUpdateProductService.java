package com.tecnodestrezaconsulting.venta_facturacion.services;


import com.tecnodestrezaconsulting.venta_facturacion.dto.UpdateProductRequestDto;
import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import org.springframework.transaction.annotation.Transactional;

public interface IUpdateProductService {

    public Product updateProduct(UpdateProductRequestDto dto);


}
