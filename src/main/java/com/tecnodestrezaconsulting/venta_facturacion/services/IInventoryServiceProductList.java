package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryMovement;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReservation;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;

import java.math.BigDecimal;
import java.util.List;

public interface IInventoryServiceProductList {

    public void registerInventoryEntry(List<InventoryEntryDTO> entries, InventorySubtype subtype, Long purchaseId);
    public void registerManualInventoryLoad(List<ManualInventoryLoadDTO> entries);
    public void registerInventoryAdjustment(List<InventoryAdjustmentDTO> adjustments);

    public void reserveInventory(List<InventoryReservationReqDTO> requests);
    public void confirmReservation(List<Long> reservationIds);
    public void cancelReservation(List<Long> reservationIds);
    //public void registerManualExitFIFO(List<ManualInventoryExitReqDTO> request);


    public void registerManualExitFIFO(List<ManualInventoryExitReqDTO> request);


    public void registerInventoryExitFIFO(List<InventoryExitDTO> items);
    public BigDecimal getAvailableStock(Long productId, Long variantId);
    //public void createExitFromReservation(InventoryMovement entry, BigDecimal quantity, String reference);
    public void createExitFromReservation(
            InventoryMovement entry,
            BigDecimal quantity,
            String reference,
            Sale sale,
            InventoryReservation Reservation,
            Long reasonId);

}
