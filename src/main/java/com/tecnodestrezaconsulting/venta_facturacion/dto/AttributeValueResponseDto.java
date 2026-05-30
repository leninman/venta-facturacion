package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

@Data
public class AttributeValueResponseDto {
    private String attributeName;
    private String value;

    public AttributeValueResponseDto(String attributeName, String value) {
        this.attributeName = attributeName;
        this.value = value;
    }
}