package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class ManualInventoryLoadDTO {

    @NotNull(message = "El ID del producto es obligatorio")
    private Long productId;

    private Long variantId;

    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor a 0")
    private BigDecimal quantity;

    @NotNull(message = "El costo unitario es obligatorio")
    @DecimalMin(value = "0.00", message = "El costo unitario no puede ser negativo")
    private BigDecimal unitCost;

    @NotBlank(message = "La referencia no puede estar vacía")
    private String reference;

    private LocalDate date; // opcional

    private String reason;

}
