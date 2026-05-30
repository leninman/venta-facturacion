package com.tecnodestrezaconsulting.venta_facturacion.dto;


import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class InventoryEntryRequest {
    public Long productId;
    public List<Long> variantIds;
    public String reference;
    public String subtype;


}