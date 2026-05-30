package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductVariantDto {

    private String sku;
    private BigDecimal price;
    private BigDecimal stock;
    private BigDecimal unitCost;

    // Cada atributo refiere a tablas maestras por ID
    private List<AttributeValueDto> attributes;


}
