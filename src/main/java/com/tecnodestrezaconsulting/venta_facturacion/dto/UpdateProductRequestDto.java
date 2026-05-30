package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProductRequestDto {
    private Long id; // Producto a actualizar
    private String code;
    private String name;
    private String description;
    private boolean active;

    // IDs de tablas maestras seleccionadas en los combos:
    private Long divisionId;
    private Long departmentId;
    private Long sectorId;
    private Long categoryId;
    private Long familyId;
    private Long subfamilyId;
    private Long productLineId;
    private Long brandId;
    private Long unitOfMeasureId;

    private List<ProductVariantDto> variants;

}
