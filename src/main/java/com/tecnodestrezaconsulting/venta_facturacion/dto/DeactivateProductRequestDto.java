package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

@Data
public class DeactivateProductRequestDto {
    private Long productId;
    private String reason;
    private String username;
}
