package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Data
public class InventoryExitRequest {

    public Long productId;
    public List<VariantSale> variants;
    public String reference;
    public String subtype;

    @Data
    public static class VariantSale {
        public Long variantId;
        public BigDecimal unitsSold;
    }


}

