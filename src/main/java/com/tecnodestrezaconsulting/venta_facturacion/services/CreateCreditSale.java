package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CreateCreditSale {

    private final CustomerRepository customerRepository;
    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final SaleCreditRepository saleCreditRepository;
    private final SaleInstallmentRepository installmentRepository;
    private final CustomerAccountRepository accountRepository;
    private final InventoryReservationRepository reservationRepository;
    private final ConfirmSale confirmSale;
    private final InstallmentCalculator installmentCalculator;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public Sale createCreditSale(SaleDTO dto) {

        if (dto == null || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new IllegalArgumentException("INVALID_SALE");
        }

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("CUSTOMER_NOT_FOUND"));

        if (saleRepository.existsByInvoiceNumber(dto.getInvoiceNumber())) {
            throw new IllegalStateException("DUPLICATE_INVOICE");
        }

        InventoryReservation reservation = null;
        boolean hasReservation = dto.getReservationCode() != null;

        if (hasReservation) {
            reservation = reservationRepository.findByCode(dto.getReservationCode())
                    .orElseThrow(() -> new IllegalArgumentException("RESERVATION_NOT_FOUND"));
        }

        // =========================
        // SALE HEADER
        // =========================
        Sale sale = new Sale();
        sale.setInvoiceNumber(dto.getInvoiceNumber());
        sale.setDate(LocalDate.now());
        sale.setCustomer(customer);
        sale.setStatus(DocumentStatus.DRAFT);
        sale.setSalePaymentType(PaymentType.CREDIT);
        sale.setReference(dto.getReference());
        sale.setNote(dto.getNote());
        sale.setItems(new ArrayList<>());

        BigDecimal productTotal = BigDecimal.ZERO;
        int line = 1;

        // =========================
        // ITEMS
        // =========================
        for (SaleItemDTO i : dto.getItems()) {

            Product product = productRepository.findById(i.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = null;

            if (i.getVariantId() != null) {
                variant = variantRepository.findById(i.getVariantId())
                        .orElseThrow(() -> new IllegalArgumentException("VARIANT_NOT_FOUND"));
            }

            BigDecimal lineTotal = i.getUnitPrice().multiply(i.getQuantity());

            SaleItem item = new SaleItem();
            item.setProduct(product);
            item.setVariant(variant);
            item.setQuantity(i.getQuantity());
            item.setUnitPrice(i.getUnitPrice());
            //item.setTotalPrice(lineTotal);--> OJO cambiar despues
            item.setSale(sale);
            item.setUnitOfMeasure(product.getUnitOfMeasure());
            item.setLineNumber(line++);

            sale.getItems().add(item);

            productTotal = productTotal.add(lineTotal);
        }

        // =========================
        // TAX (SOLO PARA FACTURA)
        // =========================
        BigDecimal tax = productTotal.multiply(new BigDecimal("0.16"))
                .setScale(2, RoundingMode.HALF_UP);

        //sale.setTotalTax(tax);  ----> Ojo cambiar despues
        //sale.setTotalAmount(productTotal.add(tax));  ----> Ojo cambiar despues

        Sale saved = saleRepository.saveAndFlush(sale);

        entityManager.flush();
        entityManager.clear();

        confirmSale.confirmSale(saved.getId(),
                hasReservation ? dto.getReservationCode() : null);

        Sale managed = saleRepository.findById(saved.getId())
                .orElseThrow();

        managed.setStatus(DocumentStatus.CONFIRMED);

        // =========================
        // 🔥 CRÉDITO (CORREGIDO)
        // =========================

        // ✔ BASE REAL (SIN IVA)
        BigDecimal baseAmount = productTotal.setScale(2, RoundingMode.HALF_UP);

        // ✔ INTERÉS
        BigDecimal interestAmount = baseAmount
                .multiply(dto.getInterestRate())
                .setScale(2, RoundingMode.HALF_UP);

        // ✔ TOTAL CRÉDITO
        BigDecimal totalCredit = baseAmount.add(interestAmount);

        // =========================
        // CUOTAS
        // =========================
        List<InstallmentPlan> plans = installmentCalculator.calculate(
                baseAmount,
                dto.getInterestRate(),
                dto.getInstallmentsCount()
        );

        BigDecimal paymentScheduleTotal = plans.stream()
                .map(InstallmentPlan::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // =========================
        // GUARDAR CRÉDITO
        // =========================
        SaleCredit credit = new SaleCredit();
        credit.setSale(managed);
        credit.setInterestRate(dto.getInterestRate());
        credit.setInstallmentsCount(dto.getInstallmentsCount());
        credit.setBaseAmount(baseAmount);
        credit.setInterestAmount(interestAmount);
        credit.setTotalCredit(totalCredit);
        //credit.setPaymentScheduleTotal(paymentScheduleTotal);

        saleCreditRepository.save(credit);

        // =========================
        // CUOTAS
        // =========================
        for (InstallmentPlan p : plans) {

            SaleInstallment inst = new SaleInstallment();
            inst.setSale(managed);
            inst.setInstallmentNumber(p.getNumber());
            inst.setAmount(p.getAmount());
            inst.setPrincipalAmount(p.getPrincipal());
            inst.setInterestAmount(p.getInterest());
            inst.setPaidAmount(BigDecimal.ZERO);
            inst.setDueDate(LocalDate.now().plusMonths(p.getNumber()));
            inst.setStatus(InstallmentStatus.PENDING);

            installmentRepository.save(inst);
        }

        // =========================
        // CUENTA CLIENTE
        // =========================
        CustomerAccount acc = accountRepository.findByCustomerId(managed.getCustomer().getId())
                .orElseGet(() -> {
                    CustomerAccount a = new CustomerAccount();
                    a.setCustomerId(managed.getCustomer().getId());
                    a.setTotalDebt(BigDecimal.ZERO);
                    a.setBalance(BigDecimal.ZERO);
                    return a;
                });

        acc.setTotalDebt(acc.getTotalDebt().add(totalCredit));
        acc.setBalance(acc.getBalance().add(totalCredit));

        accountRepository.save(acc);

        return managed;
    }
}