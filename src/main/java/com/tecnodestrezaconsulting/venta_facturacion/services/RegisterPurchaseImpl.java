package com.tecnodestrezaconsulting.venta_facturacion.services;


import com.tecnodestrezaconsulting.venta_facturacion.dto.PurchaseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.PurchaseItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.ReceiveItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;



@Service
@RequiredArgsConstructor
public class RegisterPurchaseImpl implements IRegisterPurchase {

    private final PurchaseRepository purchaseRepo;
    private final PurchaseItemRepository purchaseItemRepo;
    private final InventoryServiceProductListImpl inventoryServiceProductListImpl;
    private final ProductRepository productRepo;
    private final ProductVariantRepository variantRepo;
    private final SupplierRepository supplierRepo;
    private final ReceivePurchase receivePurchase;

    @Transactional
    @Override
    public void registerPurchase(PurchaseDTO purchaseDTO, InventorySubtype inventorySubtype) {

        if (purchaseDTO == null || purchaseDTO.getItems() == null || purchaseDTO.getItems().isEmpty()) {
            throw new IllegalArgumentException("INVALID_PURCHASE: EMPTY_ITEMS");
        }

        Long supplierId = purchaseDTO.getSupplierId();

        Supplier supplier = supplierRepo.findById(supplierId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "SUPPLIER_NOT_FOUND: " + supplierId));

        // 🔥 CORRECTO: ahora se usa supplierId directamente
        if (purchaseRepo.existsBySupplierAndInvoiceNumber(
                supplier,
                purchaseDTO.getInvoiceNumber())) {

            throw new IllegalStateException("DUPLICATE_INVOICE_NUMBER_FOR_SUPPLIER");
        }

        Purchase purchase = new Purchase();
        purchase.setInvoiceNumber(purchaseDTO.getInvoiceNumber());
        purchase.setDate(purchaseDTO.getDate() != null ? purchaseDTO.getDate() : LocalDate.now());
        purchase.setReference(purchaseDTO.getReference());
        purchase.setNote(purchaseDTO.getNote());
        purchase.setStatus(DocumentStatus.REGISTERED);
        purchase.setPurchasePaymentType(purchaseDTO.getPurchaseType());
        purchase.setSupplier(supplier);

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;

        List<PurchaseItem> itemsToSave = new ArrayList<>();
        List<ReceiveItemDTO> receiveItems = new ArrayList<>();

        int line = 1;

        for (PurchaseItemDTO itemDTO : purchaseDTO.getItems()) {

            if (itemDTO.getQuantity() == null || itemDTO.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("INVALID_QUANTITY");
            }

            if (itemDTO.getUnitCost() == null || itemDTO.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("INVALID_UNIT_COST");
            }

            Product product = productRepo.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = (itemDTO.getVariantId() != null)
                    ? variantRepo.findById(itemDTO.getVariantId())
                    .orElseThrow(() -> new IllegalArgumentException("VARIANT_NOT_FOUND"))
                    : null;

            BigDecimal subtotal = itemDTO.getUnitCost().multiply(itemDTO.getQuantity());

            BigDecimal taxRate = new BigDecimal("0.16");
            BigDecimal tax = subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);

            PurchaseItem item = new PurchaseItem();
            item.setPurchase(purchase);
            item.setLineNumber(line++);
            item.setProduct(product);
            item.setVariant(variant);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitCost(itemDTO.getUnitCost());
            item.setTaxAmount(tax);
            item.setTotalCost(total);
            item.setUnitOfMeasure(product.getUnitOfMeasure());

            itemsToSave.add(item);

            totalAmount = totalAmount.add(total);
            totalTax = totalTax.add(tax);

            ReceiveItemDTO receiveItem = new ReceiveItemDTO();
            receiveItem.setProductId(itemDTO.getProductId());
            receiveItem.setVariantId(itemDTO.getVariantId());
            receiveItem.setReceivedQuantity(itemDTO.getQuantity());
            receiveItem.setUnitCost(itemDTO.getUnitCost());

            receiveItems.add(receiveItem);
        }

        purchase.setTotalAmount(totalAmount);
        purchase.setTotalTax(totalTax);

        purchaseRepo.save(purchase);
        purchaseItemRepo.saveAll(itemsToSave);


    }


}
