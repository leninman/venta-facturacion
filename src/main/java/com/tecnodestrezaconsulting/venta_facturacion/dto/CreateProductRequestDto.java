package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateProductRequestDto {

    private String code;
    private String name;
    private String description;

    private Long divisionId;
    private Long departmentId;
    private Long sectorId;
    private Long categoryId;
    private Long familyId;
    private Long subfamilyId;
    private Long productLineId;
    private Long brandId;
    private Long unitOfMeasureId;

    // Usado si no se crean variantes
    private BigDecimal price;
    private BigDecimal stock;
    private BigDecimal unitCost;

    // Lista de variantes opcionales
    private List<ProductVariantDto> variants;
}


