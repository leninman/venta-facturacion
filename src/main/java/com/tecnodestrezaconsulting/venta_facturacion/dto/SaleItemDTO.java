package com.tecnodestrezaconsulting.venta_facturacion.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/*@Data
public class SaleItemDTO {

    @NotNull(message = "El producto es obligatorio")
    private Long productId;

    private Long variantId;

    private Long reservationId;

    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "La cantidad debe ser mayor a 0")
    private BigDecimal quantity;

    @NotNull(message = "El precio unitario es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal unitPrice;

    @Size(max = 50, message = "La unidad de medida no debe exceder 50 caracteres")
    private String unitOfMeasure;

    @Size(max = 255, message = "La nota no debe exceder 255 caracteres")
    private String note;
}*/



import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SaleItemDTO {

    @NotNull(message = "El producto es obligatorio")
    private Long productId;

    private Long variantId;

    private Long reservationId;

    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "La cantidad debe ser mayor a 0")
    private BigDecimal quantity;

    @NotNull(message = "El precio unitario es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal unitPrice;

    // 🔥 NUEVO CAMPO
    @DecimalMin(value = "0.0", inclusive = true, message = "El descuento no puede ser negativo")
    private BigDecimal discount;

    @Size(max = 50, message = "La unidad de medida no debe exceder 50 caracteres")
    private String unitOfMeasure;

    @Size(max = 255, message = "La nota no debe exceder 255 caracteres")
    private String note;
}