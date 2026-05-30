package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.models.AdjustmentType;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventorySubtype;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ManagementCreditDebitNote {

    private final IRegisterPurchaseReturn registerPurchaseReturn;
    private final IRegisterSaleReturn registerSaleReturn;
    private final ICreditNoteService creditNoteService;
    private final IDebitNoteService debitNoteService;
    private final IInventoryServiceProductList inventoryService;

    /**
    1. Devolución en compra
    Reduce Inventario y registra nota de crédito de compra (para efectos internos)
    */
    @Transactional
    public void processPurchaseReturn(PurchaseReturnDTO dto) {

        // 1. Registrar la devolución en compra y le da salida a inventario
        registerPurchaseReturn.registerPurchaseReturn(dto);

        // 2. Registrar nota de crédito con IVA
        //Nota de Crédito de Compra emitida por el proveedor hacia ti.
        creditNoteService.emitPurchaseCreditNote(dto.getCreditNote());

    }

    /**
     * 2. Devolución en venta
     * Incrementa inventario y emite nota de crédito de venta
     */
    @Transactional
    public void processSaleReturn(SaleReturnDTO dto) {
        // 1. Registrar la devolución en venta y le da entrada a inventario
        registerSaleReturn.registerSaleReturn(dto);

        // 2. Emitir nota de crédito con IVA
        //Nota de Crédito de Venta que tú emites al cliente.
        creditNoteService.emitSaleCreditNote(dto.getCreditNote());
    }

    /**
     * 3. Corrección de factura de venta.
     * Ajusta la factura por errores o diferencias (precio, ítems, impuestos).
     * Genera nota de crédito o débito según el tipo de ajuste.
     */
    @Transactional
    public void correctSaleInvoice(SaleCorrectionDTO dto) {
        if (dto.getType() == AdjustmentType.CREDIT) {
            // Se corrige con nota de crédito (reduce cuenta por cobrar y débito fiscal)
            // Reduces lo que el cliente te debe (cuentas por cobrar).
            creditNoteService.emitSaleCreditNote(dto.getCreditNote());
        } else if (dto.getType() == AdjustmentType.DEBIT) {
            // Se corrige con nota de débito (aumenta cuenta por cobrar y débito fiscal)
            // Aumentas lo que el cliente te debe.
            debitNoteService.emitSalesDebitNote(dto.getDebitNote());
        } else {
            throw new IllegalArgumentException("Tipo de corrección no soportado");
        }
    }

    /**
     * 4. Corrección de factura de compra.
     * Ajusta la factura por errores o diferencias (precio, ítems, impuestos).
     * Genera nota de crédito o débito según el tipo de ajuste.
     */
    @Transactional
    public void correctPurchaseInvoice(PurchaseCorrectionDTO dto) {
        if (dto.getType() == AdjustmentType.CREDIT) {
            // Se corrige con nota de crédito de compra
            // Reduces lo que tú le debes al proveedor (cuentas por pagar).
            creditNoteService.emitPurchaseCreditNote(dto.getCreditNote());
        } else if (dto.getType() == AdjustmentType.DEBIT) {
            // Se corrige con nota de débito de compra
            // Aumentas lo que tú le debes al proveedor (cuentas por pagar).
            debitNoteService.emitPurchaseDebitNote(dto.getDebitNote());
        } else {
            throw new IllegalArgumentException("Tipo de corrección no soportado");
        }
    }

    /**
     * 5. Ajustes en compras.
     * Registra recargos o diferencias en una compra ya registrada.
     * Genera nota de débito de compra (aumenta cuenta por pagar y crédito fiscal).

     * Ejemplo caso de uso:

     * Compraste 100 metros de tela a un proveedor, se registró la compra y se recibió la mercancía.     *
     * Días después, el proveedor notifica que se olvidó de incluir 20 metros más en la factura,     *
     * pero los 20 metros si fueron entregados y se encuentran ya en tu almacén.
     * Nota: La factura original fue hecha por 80 metros.
     */
    @Transactional
    public void processPurchaseAdjustment(PurchaseAdjustmentDTO dto) {
        // Registrar nota de débito con IVA (crédito fiscal)
        debitNoteService.emitPurchaseDebitNote(dto.getDebitNote());
        /*
         * Si el ajuste incluye ítems nuevos o cantidades adicionales, se registra una entrada en inventario.
         *
         * Siguiendo el ejemplo anterior, si al momento de la recepción sólo se registraron 80 metros de tela
         * (por creer que esa era la cantidad entregada), pero en realidad llegaron 100 metros,
         * entonces se deben registrar como entrada los 20 metros faltantes.
         */
        if (dto.getInventoryEntries() != null && !dto.getInventoryEntries().isEmpty()) {
            inventoryService.registerInventoryEntry(dto.getInventoryEntries(), InventorySubtype.MANUAL_ADJUSTMENT, null);
        }
    }


    /**
     * 6. Recargo al cliente.
     * Carga adicionales después de la venta (gastos, errores, productos omitidos).
     * Genera nota de débito de venta (aumenta cuenta por cobrar y débito fiscal).
     *
     * Ejemplo caso de uso:
     * Una tienda vendió 5 camisas a un cliente mayorista y le emitió la factura.
     * Días después, el cliente llama para pedir 2 camisas adicionales del mismo pedido,
     * y se acuerda cargarlas al crédito ya existente, sin hacer una nueva factura,
     * sino como un recargo post-venta.
     */
    @Transactional
    public void chargeCustomerAdditional(SaleAdditionalChargeDTO dto) {
        // Registrar nota de débito con IVA (débito fiscal)
        debitNoteService.emitSalesDebitNote(dto.getDebitNote());

        if (dto.getInventoryMovements() != null && !dto.getInventoryMovements().isEmpty()) {
            inventoryService.registerInventoryExitFIFO(dto.getInventoryMovements());
        }
    }
}
