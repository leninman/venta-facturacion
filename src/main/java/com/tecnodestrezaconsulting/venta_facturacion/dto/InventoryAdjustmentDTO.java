package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.models.AdjustmentSourceType;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReason;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*@Data
public class InventoryAdjustmentDTO {
    
    @NotNull(message = "El ID del producto es obligatorio")
    private Long productId;
    
    private Long variantId;
    
    @NotNull(message = "La cantidad del ajuste es obligatoria, puede ser positiva (sobrante) o negativa (merma)")
    private BigDecimal quantity;
    
    // Opcional en el objeto, pero requerido en la lógica si es positivo
    private BigDecimal unitCost;
    
    @NotBlank(message = "El motivo (reason) del ajuste es obligatorio para la auditoría")
    private String reason;
    
    private LocalDate date; // opcional, registrará hoy si no se envía

}*/

@Data
public class InventoryAdjustmentDTO {

    @NotNull(message = "Product ID is required")
    private Long productId;

    private Long variantId;

    @NotNull(message = "Quantity is required (positive or negative)")
    private BigDecimal quantity;

    private BigDecimal unitCost;

    // ✔ SOLO ID (limpio y consistente)
    @NotNull(message = "Reason is required")
    private Long reasonId;

    private LocalDate date;

    private String reference;

    private AdjustmentSourceType sourceType;

    private Long sourceDocumentId;

    // ✔ estado del inventario
    //@NotNull(message = "Status is required")
    private InventoryStatus status;
}
