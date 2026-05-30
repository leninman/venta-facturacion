package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductVariantResponseDto {
    private Long id;
    private String sku;
    private BigDecimal stock;
    private BigDecimal price;
    private List<AttributeValueResponseDto> attributes;

    public ProductVariantResponseDto(Long id, String sku, BigDecimal stock, BigDecimal price, List<AttributeValueResponseDto> attributes) {
        this.id = id;
        this.sku = sku;
        this.stock = stock;
        this.price = price;
        this.attributes = attributes;
    }
}
