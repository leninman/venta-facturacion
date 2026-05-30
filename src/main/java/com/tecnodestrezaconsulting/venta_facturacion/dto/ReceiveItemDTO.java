package com.tecnodestrezaconsulting.venta_facturacion.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ReceiveItemDTO {

    // 🔗 Producto recibido
    private Long productId;

    // 🔗 Variante (si aplica)
    private Long variantId;

    // 📦 Cantidad realmente recibida
    private BigDecimal receivedQuantity;

    // 💰 Costo unitario real de recepción
    private BigDecimal unitCost;

    // 🔗 Línea de compra original
    private Long purchaseItemId;

    // 📝 Observación
    private String note;

    @NotNull(message = "REASON_ID_REQUIRED")
    private Long reasonId;   // 👈 ESTE ES EL QUE TE FALTA
}
