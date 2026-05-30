package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.InventoryExitDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.PurchaseReturnDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.PurchaseReturnItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.ProductRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.ProductVariantRepository_preli;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.PurchaseRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.PurchaseReturnRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class RegisterPurchaseReturnImpl implements IRegisterPurchaseReturn{


    private final PurchaseReturnRepository purchaseReturnRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository_preli productVariant;
    private final InventoryServiceProductListImpl inventoryServiceProductListImpl;



    @Transactional
    @Override
    public PurchaseReturn registerPurchaseReturn(PurchaseReturnDTO returnDTO) {

        // 🔥 1. Fetch original purchase
        Purchase purchase = purchaseRepository.findById(returnDTO.getOriginalPurchaseId())
                .orElseThrow(() -> new EntityNotFoundException("PURCHASE_NOT_FOUND"));

        // 🔥 2. Create return header
        PurchaseReturn purchaseReturn = new PurchaseReturn();

        purchaseReturn.setReturnNumber(returnDTO.getNumber());
        purchaseReturn.setDate(LocalDate.now());
        purchaseReturn.setReference(returnDTO.getReference());
        purchaseReturn.setNote(returnDTO.getNote());
        purchaseReturn.setStatus(InventorySubtype.PURCHASE_RETURN);

        purchaseReturn.setSupplier(purchase.getSupplier());
        purchaseReturn.setOriginalPurchase(purchase);

        purchaseReturnRepository.save(purchaseReturn);

        // =========================================================
        // 🔥 ERP VALIDATION MAP (control total por compra)
        // =========================================================
        BigDecimal alreadyReturnedTotal =
                purchaseReturnRepository.sumReturnedQuantityByPurchaseId(purchase.getId());

        if (alreadyReturnedTotal == null) {
            alreadyReturnedTotal = BigDecimal.ZERO;
        }

        // calcular total comprado
        BigDecimal purchasedTotal = purchase.getItems()
                .stream()
                .map(i -> i.getQuantity())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal requestTotal = BigDecimal.ZERO;

        List<InventoryExitDTO> inventoryExits = new ArrayList<>();

        for (PurchaseReturnItemDTO itemDTO : returnDTO.getItems()) {

            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "PRODUCT_NOT_FOUND: " + itemDTO.getProductId()
                    ));

            ProductVariant variant = null;

            if (itemDTO.getVariantId() != null) {
                variant = productVariant.findById(itemDTO.getVariantId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "VARIANT_NOT_FOUND: " + itemDTO.getVariantId()
                        ));
            }

            // =========================================================
            // 🔥 ERP RULE: accumulate requested return
            // =========================================================
            requestTotal = requestTotal.add(itemDTO.getQuantity());

            BigDecimal projectedTotal = alreadyReturnedTotal.add(requestTotal);

            if (projectedTotal.compareTo(purchasedTotal) > 0) {
                throw new IllegalStateException(
                        "RETURN_EXCEEDS_PURCHASE_LIMIT: purchased=" + purchasedTotal +
                                ", alreadyReturned=" + alreadyReturnedTotal +
                                ", requested=" + requestTotal
                );
            }

            // =========================================================

            PurchaseReturnItem item = new PurchaseReturnItem();
            item.setPurchaseReturn(purchaseReturn);
            item.setProduct(product);
            item.setVariant(variant);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitCost(itemDTO.getUnitCost());
            item.setTotalCost(itemDTO.getUnitCost().multiply(itemDTO.getQuantity()));
            item.setNote(itemDTO.getNote());

            purchaseReturnRepository.save(item);

            InventoryExitDTO exitDTO = new InventoryExitDTO();
            exitDTO.setProductId(product.getId());
            exitDTO.setVariantId(variant != null ? variant.getId() : null);
            exitDTO.setQuantity(itemDTO.getQuantity());
            exitDTO.setUnitCost(itemDTO.getUnitCost());
            exitDTO.setReference(purchaseReturn.getReference());
            exitDTO.setSubtype(InventorySubtype.PURCHASE_RETURN);

            inventoryExits.add(exitDTO);
        }

        // 🔥 FIFO unchanged (safe)
        inventoryServiceProductListImpl.registerInventoryExitFIFO(inventoryExits);

        return purchaseReturn;
    }
}



