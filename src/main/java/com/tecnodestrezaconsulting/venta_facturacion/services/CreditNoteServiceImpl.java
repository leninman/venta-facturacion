package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.CreditNoteDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.CreditNoteItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditNoteServiceImpl implements ICreditNoteService {

    private final ProductVariantRepository_preli variantRepo;
    private final SaleRepository saleRepo;
    private final CreditNoteRepository creditNoteRepo;
    //private final PurchaseReturnRepository purchaseReturnRepo;
    private final PurchaseRepository purchaseRepo;

    @Override
    @Transactional
    public CreditNote emitSaleCreditNote(CreditNoteDTO dto) {
        Sale sale = saleRepo.findById(dto.getSaleId())
                .orElseThrow(() -> new RuntimeException("Sale not found"));

        CreditNote note = new CreditNote();
        note.setDate(dto.getDate());
        note.setReason(dto.getReason());
        note.setSale(sale);
        note.setAffectedInvoiceNumber(dto.getAffectedInvoiceNumber());

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal base = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;

        List<CreditNoteItem> items = new ArrayList<>();
        for (CreditNoteItemDTO itemDTO : dto.getItems()) {
            ProductVariant variant = variantRepo.findById(itemDTO.getVariantId())
                    .orElseThrow(() -> new RuntimeException("Variant not found"));

            BigDecimal subtotal = itemDTO.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            BigDecimal taxAmount = subtotal.multiply(new BigDecimal("0.16")); // 16% VAT

            CreditNoteItem item = new CreditNoteItem();
            item.setCreditNote(note);
            item.setVariant(variant);
            item.setQuantity(itemDTO.getQuantity());
            item.setPrice(itemDTO.getPrice());
            item.setSubtotal(subtotal);
            item.setTax(taxAmount);

            base = base.add(subtotal);
            tax = tax.add(taxAmount);
            total = total.add(subtotal.add(taxAmount));
            items.add(item);
        }

        note.setBaseAmount(base);
        note.setTaxAmount(tax);
        note.setTotalAmount(total);
        note.setItems(items);

        return creditNoteRepo.save(note);
    }

    @Override
    @Transactional
    public CreditNote emitPurchaseCreditNote(CreditNoteDTO dto) {
        // Obtener la compra original
        Purchase purchase = purchaseRepo.findById(dto.getPurchaseId())
                .orElseThrow(() -> new RuntimeException("Purchase not found"));

        // Crear la nota de crédito y asociarla a la compra
        CreditNote note = new CreditNote();
        note.setDate(dto.getDate());
        note.setReason(dto.getReason());
        note.setPurchase(purchase);  // Correcto: referencia la compra original
        note.setAffectedInvoiceNumber(dto.getAffectedInvoiceNumber());

        // Calcular totales de los items
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal base = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;

        List<CreditNoteItem> items = new ArrayList<>();
        for (CreditNoteItemDTO itemDTO : dto.getItems()) {
            ProductVariant variant = variantRepo.findById(itemDTO.getVariantId())
                    .orElseThrow(() -> new RuntimeException("Variant not found"));

            BigDecimal subtotal = itemDTO.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            BigDecimal taxAmount = subtotal.multiply(new BigDecimal("0.16")); // IVA 16%

            CreditNoteItem item = new CreditNoteItem();
            item.setCreditNote(note);
            item.setVariant(variant);
            item.setQuantity(itemDTO.getQuantity());
            item.setPrice(itemDTO.getPrice());
            item.setSubtotal(subtotal);
            item.setTax(taxAmount);

            base = base.add(subtotal);
            tax = tax.add(taxAmount);
            total = total.add(subtotal.add(taxAmount));
            items.add(item);
        }

        note.setBaseAmount(base);
        note.setTaxAmount(tax);
        note.setTotalAmount(total);
        note.setItems(items);

        // Guardar la nota de crédito
        return creditNoteRepo.save(note);
    }


}

