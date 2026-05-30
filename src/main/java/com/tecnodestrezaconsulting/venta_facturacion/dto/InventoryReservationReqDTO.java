package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class InventoryReservationReqDTO {

    private Long saleId;
    private Long productId;
    private String reference;

    // 🔥 AGREGAR ESTO
    private String notes;

    private List<VariantReservation> variants;

    @Data
    public static class VariantReservation {
        private Long variantId;
        private BigDecimal reservedUnits;
    }
}






