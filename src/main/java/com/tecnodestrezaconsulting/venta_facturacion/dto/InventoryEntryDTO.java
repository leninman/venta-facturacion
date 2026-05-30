package com.tecnodestrezaconsulting.venta_facturacion.dto;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryStatus;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/*@Data
public class InventoryEntryDTO {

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
    
    @NotNull(message = "El subtipo de movimiento es obligatorio")
    private InventorySubtype subtype;
    
    private LocalDate date;

    private String reason;

}*/

@Data
public class InventoryEntryDTO {

    @NotNull(message = "El ID del producto es obligatorio")
    private Long productId;

    private Long variantId;

    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.01", message = "La cantidad debe ser mayor a 0")
    private BigDecimal quantity;

    @NotNull(message = "El costo unitario es obligatorio")
    @DecimalMin(value = "0.00", message = "El costo unitario no puede ser negativo")
    private BigDecimal unitCost;

    //@NotBlank(message = "La referencia no puede estar vacía")
    private String reference;

    //@NotNull(message = "El subtipo de movimiento es obligatorio")
    private InventorySubtype subtype;

    private LocalDate date;

    //private String reason;

    private Long reasonId;

    // 🔥 NUEVO: trazabilidad ERP
    private Long purchaseId;
    private Long purchaseItemId;

    // ✔ estado del inventario
    private InventoryStatus status;
}
