package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/*@Data
public class ManualInventoryExitReqDTO {

    private String reference;
    private List<Item> items;
    private String reason;

    @Data
    public static class Item {
        private Long productId;
        private Long variantId;
        private BigDecimal quantity;
        private String reason;
        private LocalDate date; // opcional
    }


}*/

@Data
public class ManualInventoryExitReqDTO {

    @NotNull
    private Long productId;

    @NotNull
    private Long variantId;

    @NotNull
    @Positive
    private BigDecimal quantity;

    private String reference;

    //private String reason;

    private Long reasonId;

    private InventorySubtype subtype;
}
