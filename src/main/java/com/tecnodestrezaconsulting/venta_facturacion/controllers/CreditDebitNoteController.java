package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.services.ManagementCreditDebitNote;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class CreditDebitNoteController {

    private final ManagementCreditDebitNote managementCreditDebitNote;

    @PostMapping("/purchase-return")
    public ResponseEntity<String> processPurchaseReturn(@Valid @RequestBody PurchaseReturnDTO dto) {
        managementCreditDebitNote.processPurchaseReturn(dto);
        return ResponseEntity.ok("Devolución de compra y nota de crédito procesadas exitosamente.");
    }


    @PostMapping("/sale-return")
    public ResponseEntity<String> processSaleReturn(@Valid @RequestBody SaleReturnDTO dto) {
        managementCreditDebitNote.processSaleReturn(dto);
        return ResponseEntity.ok("Devolución de venta y nota de crédito emitidas exitosamente.");
    }

    @PostMapping("/correct-sale")
    public ResponseEntity<String> correctSaleInvoice(@Valid @RequestBody SaleCorrectionDTO dto) {
        managementCreditDebitNote.correctSaleInvoice(dto);
        return ResponseEntity.ok("Corrección de factura de venta registrada exitosamente.");
    }

    @PostMapping("/correct-purchase")
    public ResponseEntity<String> correctPurchaseInvoice(@Valid @RequestBody PurchaseCorrectionDTO dto) {
        managementCreditDebitNote.correctPurchaseInvoice(dto);
        return ResponseEntity.ok("Corrección de factura de compra registrada exitosamente.");
    }

    @PostMapping("/adjust-purchase")
    public ResponseEntity<String> processPurchaseAdjustment(@Valid @RequestBody PurchaseAdjustmentDTO dto) {
        managementCreditDebitNote.processPurchaseAdjustment(dto);
        return ResponseEntity.ok("Ajuste de compra y entrada de inventario procesados exitosamente.");
    }

    @PostMapping("/additional-charge")
    public ResponseEntity<String> chargeCustomerAdditional(@Valid @RequestBody SaleAdditionalChargeDTO dto) {
        managementCreditDebitNote.chargeCustomerAdditional(dto);
        return ResponseEntity.ok("Recargo adicional al cliente procesado exitosamente.");
    }
}
