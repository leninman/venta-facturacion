package com.tecnodestrezaconsulting.venta_facturacion.models;

import com.tecnodestrezaconsulting.venta_facturacion.dto.ReceiveItemDTO;
import lombok.Data;

import java.util.List;

@Data
public class ReceivePurchaseRequest {

    private List<ReceiveItemDTO> items;

    private InventorySubtype subtype;

}