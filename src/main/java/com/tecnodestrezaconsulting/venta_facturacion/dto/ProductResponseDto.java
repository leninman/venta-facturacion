package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDto {
    private Long id;
    private String code;
    private String name;
    private String description;
    private boolean active;

    // Campos nuevos para jerarquía
    private String divisionName;
    private String departmentName;
    private String sectorName;
    private String categoryName;
    private String familyName;
    private String subfamilyName;
    private String productLineName;
    private String brandName;
    private String unitOfMeasureName;
    private List<ProductVariantResponseDto> variants;



}
