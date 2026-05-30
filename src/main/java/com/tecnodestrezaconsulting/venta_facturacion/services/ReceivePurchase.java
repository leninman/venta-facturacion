package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.InventoryAdjustmentDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.InventoryEntryDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.ReceiveItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ReceivePurchase {

    private final PurchaseRepository purchaseRepo;
    private final PurchaseItemRepository purchaseItemRepo;
    private final ProductRepository productRepo;
    private final ProductVariantRepository variantRepo;
    private final IInventoryServiceProductList inventoryServiceProductListImpl;
    private final InventoryMovementRepository inventoryRepo;


    @Transactional
    public void receivePurchase(Long purchaseId,
                                List<ReceiveItemDTO> items,
                                InventorySubtype subtype) {

        System.out.println("items"+ items.get(0).getReasonId());

        Purchase purchase = purchaseRepo.findById(purchaseId)
                .orElseThrow(() -> new IllegalArgumentException("PURCHASE_NOT_FOUND"));

        if (purchase.getStatus() == DocumentStatus.CANCELLED) {
            throw new IllegalStateException("PURCHASE_CANCELLED");
        }

        if (purchase.getStatus() == DocumentStatus.FULLY_RECEIVED) {
            throw new IllegalStateException("PURCHASE_ALREADY_COMPLETED");
        }

        List<InventoryEntryDTO> inventoryEntries = new ArrayList<>();
        List<PurchaseItem> itemsToUpdate = new ArrayList<>();

        for (ReceiveItemDTO dto : items) {

            System.out.println("productId = " + dto.getProductId());
            System.out.println("variantId = " + dto.getVariantId());
            System.out.println("receivedQuantity = " + dto.getReceivedQuantity());

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = (dto.getVariantId() != null)
                    ? variantRepo.findById(dto.getVariantId())
                    .orElseThrow(() -> new IllegalArgumentException("VARIANT_NOT_FOUND"))
                    : null;

            PurchaseItem purchaseItem = purchaseItemRepo
                    .findByPurchaseAndProductAndVariant(
                            purchase.getId(),
                            product.getId(),
                            variant != null ? variant.getId() : null
                    )
                    .orElseThrow(() -> new IllegalStateException("ITEM_NOT_IN_PURCHASE"));

            BigDecimal purchasedQty = purchaseItem.getQuantity();

            BigDecimal alreadyReceived = purchaseItem.getReceivedQuantity();
            if (alreadyReceived == null) alreadyReceived = BigDecimal.ZERO;

            BigDecimal requestedQty = dto.getReceivedQuantity();

            if (requestedQty == null || requestedQty.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("INVALID_RECEIVED_QUANTITY");
            }

            BigDecimal availableQty = purchasedQty.subtract(alreadyReceived);

            BigDecimal normalQty = requestedQty.min(availableQty);
            BigDecimal excessQty = requestedQty.subtract(availableQty).max(BigDecimal.ZERO);

            // =========================
            // ✔ RECEPCIÓN NORMAL
            // =========================
            if (normalQty.compareTo(BigDecimal.ZERO) > 0) {

                InventoryEntryDTO entry = new InventoryEntryDTO();
                entry.setProductId(product.getId());
                entry.setVariantId(variant != null ? variant.getId() : null);
                entry.setQuantity(normalQty);
                entry.setUnitCost(purchaseItem.getUnitCost());
                entry.setReference("RECEIPT-" + purchase.getInvoiceNumber());
                entry.setSubtype(subtype);
                entry.setPurchaseId(purchase.getId());
                entry.setPurchaseItemId(purchaseItem.getId());
                entry.setReasonId(dto.getReasonId());
                entry.setStatus(InventoryStatus.AVAILABLE);

                inventoryEntries.add(entry);

                // 🔥 ACTUALIZAR RECEPCIÓN REAL
                purchaseItem.setReceivedQuantity(alreadyReceived.add(normalQty));
                itemsToUpdate.add(purchaseItem);
            }

            // =========================
            // ⚠️ EXCESO
            // =========================
            if (excessQty.compareTo(BigDecimal.ZERO) > 0) {

                InventoryReason inventoryReason = new InventoryReason();
                inventoryReason.setId(8L);

                InventoryAdjustmentDTO adjustment = new InventoryAdjustmentDTO();
                adjustment.setProductId(product.getId());
                adjustment.setVariantId(variant != null ? variant.getId() : null);
                adjustment.setQuantity(excessQty);
                adjustment.setUnitCost(purchaseItem.getUnitCost());
                adjustment.setReference("OVER_RECEIPT-" + purchase.getInvoiceNumber());

                // 🔥 ahora correcto
                // ✔ ID del catálogo de razones (NO entidad)
                adjustment.setReasonId(8L);

                // ✔ estado del inventario
                adjustment.setStatus(InventoryStatus.PENDING_APPROVAL);

                adjustment.setSourceType(AdjustmentSourceType.PURCHASE_RECEIPT);
                adjustment.setSourceDocumentId(purchase.getId());

                inventoryServiceProductListImpl.registerInventoryAdjustment(List.of(adjustment));
            }
        }

        // =========================
        // 🔥 INVENTARIO
        // =========================
        if (!inventoryEntries.isEmpty()) {
            inventoryServiceProductListImpl.registerInventoryEntry(inventoryEntries, subtype, purchaseId);
        }

        // =========================
        // 🔥 PERSISTIR ITEMS
        // =========================
        if (!itemsToUpdate.isEmpty()) {
            purchaseItemRepo.saveAll(itemsToUpdate);
        }

        // =========================
        // 🔥 ESTADO FINAL
        // =========================
        boolean fullyReceived = purchaseItemRepo.areAllItemsFullyReceived(purchaseId);

        purchase.setStatus(
                fullyReceived
                        ? DocumentStatus.FULLY_RECEIVED
                        : DocumentStatus.PARTIALLY_RECEIVED
        );

        purchaseRepo.save(purchase);
    }

}
