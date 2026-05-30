package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import com.tecnodestrezaconsulting.venta_facturacion.models.ReceivePurchaseRequest;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.services.*;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final IInventoryServiceProductList inventoryServiceProductList;
    private final IRegisterPurchase purchaseService;
    private final IRegisterSale registerSaleService;
    private final ReceivePurchase receivePurchaseService;
    private final DispatchSale saleService;
    private final CancelSale cancelSaleService;
    private final CreateCreditSale createCreditSale;

    @PostMapping("/register-purchase")
    public ResponseEntity<String> registerPurchase(@Valid @RequestBody PurchaseDTO purchaseDTO) {
        purchaseService.registerPurchase(purchaseDTO, InventorySubtype.PURCHASE);
        return ResponseEntity.ok("Compra registrada exitosamente.");
    }


    @PostMapping("/{purchaseId}/receive")
    public ResponseEntity<Void> receivePurchase(
            @PathVariable Long purchaseId,
            @RequestBody ReceivePurchaseRequest request
    ) {

        receivePurchaseService.receivePurchase(
                purchaseId,
                request.getItems(),
                InventorySubtype.PURCHASE
        );

        return ResponseEntity.ok().build();
    }


    @PostMapping("/register-sale")
    public ResponseEntity<SaleDTO> registerSale(@Valid @RequestBody SaleDTO saleDTO) {
        SaleDTO responseDTO = registerSaleService.registerSale(saleDTO, InventorySubtype.SALE);
        System.out.println("CLASE DTO::::"+saleDTO.getClass());
        return ResponseEntity.ok(responseDTO);
    }

    @PatchMapping("/cancel-sale")
    public ResponseEntity<String> cancelSale(@RequestBody SaleDTO dto) {

        cancelSaleService.cancelSale(dto.getId());

        return ResponseEntity.ok("Sale cancelled successfully");
    }


    @PostMapping("/credit-sale")
    public ResponseEntity<Map<String, Object>> createCreditSale(@RequestBody @Valid SaleDTO dto) {

        Sale sale = createCreditSale.createCreditSale(dto);

        return ResponseEntity.ok(Map.of(
                "message", "Credit sale created successfully",
                "saleId", sale.getId()
        ));
    }


    /*@PostMapping("/{saleId}/dispatch")
    public ResponseEntity<String> dispatchSale(@PathVariable Long saleId) {
        saleService.dispatchSale(saleId);
        return ResponseEntity.ok("Sale dispatched and inventory updated successfully");

    }*/

    /*@PostMapping("/{saleId}/dispatch")
    public ResponseEntity<String> dispatchSale(
            @PathVariable Long saleId,
            @RequestParam(defaultValue = "3") Long reasonId
    ) {
        saleService.dispatchSale(saleId, reasonId);
        return ResponseEntity.ok("Sale dispatched and inventory updated successfully");
    }*/

    @PostMapping("/{saleId}/dispatch")
    public ResponseEntity<String> dispatchSale(
            @PathVariable Long saleId,
            @RequestParam(defaultValue = "3") Long reasonId,
            @RequestParam(required = false) String reservationCode
    ) {
        saleService.dispatchSale(saleId, reasonId, reservationCode);

        return ResponseEntity.ok("Sale dispatched and inventory updated successfully");
    }

    @PostMapping("/manual-load")
    public ResponseEntity<String> registerManualInventoryLoad(
            @Valid @RequestBody List<ManualInventoryLoadDTO> entries) {
        inventoryServiceProductList.registerManualInventoryLoad(entries);
        return ResponseEntity.ok("Carga manual registrada exitosamente");
    }


    /*@PostMapping("/adjustment")
    public ResponseEntity<String> registerAdjustment(
            @Valid @RequestBody List<InventoryAdjustmentDTO> adjustments) {
        inventoryServiceProductList.postInventoryAdjustment(adjustments);
        return ResponseEntity.ok("Ajuste de inventario procesado exitosamente");
    }*/

    /*@PostMapping("/adjustment")
    public ResponseEntity<String> registerAdjustment(
            @Valid @RequestBody List<InventoryAdjustmentDTO> adjustments) {

        System.out.println("🔥 CONTROLLER HIT /adjustment " + System.currentTimeMillis());

        inventoryServiceProductList.postInventoryAdjustment(adjustments);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("OK");
    }*/

    @PostMapping("/entry")
    public ResponseEntity<String> createEntry(@Valid @RequestBody List<InventoryEntryDTO> entries) {
        inventoryServiceProductList.registerInventoryEntry(entries, InventorySubtype.MANUAL_ADJUSTMENT, null);
        return ResponseEntity.ok("Entry registered successfully");
    }


    @PostMapping("/exit")
    public ResponseEntity<String> createExit(
            @Valid @RequestBody List<ManualInventoryExitReqDTO> request) {

        inventoryServiceProductList.registerManualExitFIFO(request);

        return ResponseEntity.ok("Exit registered successfully");
    }

    @PostMapping("/reserve")
    public ResponseEntity<?> reserveInventory(@Valid @RequestBody List<InventoryReservationReqDTO> requests) {
        inventoryServiceProductList.reserveInventory(requests);
        return ResponseEntity.ok("Reservas creadas exitosamente.");
    }

    @PostMapping("/confirm")
    public ResponseEntity<String> confirmReservations(@RequestBody ConfirmRequest request) {
        inventoryServiceProductList.confirmReservation(request.getReservationIds());
        return ResponseEntity.ok("Reservas confirmadas exitosamente.");
    }

    @PostMapping("reservation/cancel")
    public ResponseEntity<String> cancelReservations(@Valid @RequestBody ReservationCancelRequestDTO request) {
        inventoryServiceProductList.cancelReservation(request.getReservationIds());
        return ResponseEntity.ok("Reservas canceladas exitosamente.");
    }

}
