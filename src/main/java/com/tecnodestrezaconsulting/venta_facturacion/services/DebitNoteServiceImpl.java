package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.DebitNoteDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.DebitNoteItemDTO;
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
public class DebitNoteServiceImpl implements IDebitNoteService {


    private final ProductVariantRepository_preli variantRepo;
    private final SaleRepository saleRepo;
    private final DebitNoteRepository debitNoteRepo;
    private final PurchaseRepository purchaseRepo;


    @Override
    @Transactional
    public DebitNote emitSalesDebitNote(DebitNoteDTO dto) {
        Sale sale = saleRepo.findById(dto.getSaleId())
                .orElseThrow(() -> new RuntimeException("Sale not found"));

        DebitNote note = new DebitNote();
        note.setDate(dto.getDate());
        note.setReason(dto.getReason());
        note.setSale(sale);
        note.setAffectedInvoiceNumber(dto.getAffectedInvoiceNumber());

        BigDecimal base = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;

        List<DebitNoteItem> items = new ArrayList<>();
        for (DebitNoteItemDTO itemDTO : dto.getItems()) {
            ProductVariant variant = variantRepo.findById(itemDTO.getVariantId())
                    .orElseThrow(() -> new RuntimeException("Variant not found"));

            DebitNoteItem item = new DebitNoteItem();
            item.setDebitNote(note);
            item.setVariant(variant);
            item.setQuantity(itemDTO.getQuantity());
            item.setPrice(itemDTO.getPrice());
            item.setSubtotal(itemDTO.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            item.setTax(item.getSubtotal().multiply(new BigDecimal("0.16"))); // IVA 16%

            base = base.add(item.getSubtotal());
            tax = tax.add(item.getTax());
            total = total.add(item.getSubtotal().add(item.getTax()));

            items.add(item);
        }

        note.setBaseAmount(base);
        note.setTaxAmount(tax);
        note.setTotalAmount(total);
        note.setItems(items);

        return debitNoteRepo.save(note);
    }


    @Override
    @Transactional
    public void emitPurchaseDebitNote(DebitNoteDTO dto) {
        Purchase purchase = purchaseRepo.findById(dto.getPurchaseId())
                .orElseThrow(() -> new RuntimeException("Purchase not found"));

        DebitNote note = new DebitNote();
        note.setDate(dto.getDate());
        note.setReason(dto.getReason());
        note.setPurchase(purchase);
        note.setAffectedInvoiceNumber(dto.getAffectedInvoiceNumber());

        BigDecimal base = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;

        List<DebitNoteItem> items = new ArrayList<>();
        for (DebitNoteItemDTO itemDTO : dto.getItems()) {
            ProductVariant variant = variantRepo.findById(itemDTO.getVariantId())
                    .orElseThrow(() -> new RuntimeException("Variant not found"));

            DebitNoteItem item = new DebitNoteItem();
            item.setDebitNote(note);
            item.setVariant(variant);
            item.setQuantity(itemDTO.getQuantity());
            item.setPrice(itemDTO.getPrice());
            item.setSubtotal(itemDTO.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            item.setTax(item.getSubtotal().multiply(new BigDecimal("0.16"))); // IVA 16%

            base = base.add(item.getSubtotal());
            tax = tax.add(item.getTax());
            total = total.add(item.getSubtotal().add(item.getTax()));

            items.add(item);
        }

        note.setBaseAmount(base);
        note.setTaxAmount(tax);
        note.setTotalAmount(total);
        note.setItems(items);

        debitNoteRepo.save(note);
    }
}


