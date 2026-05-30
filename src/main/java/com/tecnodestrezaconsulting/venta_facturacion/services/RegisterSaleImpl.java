package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.factory.InvoiceContextFactory;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.events.SaleCompletedEvent;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories.ExchangeRateRepository;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class RegisterSaleImpl implements IRegisterSale {

    private final ProductRepository productRepo;
    private final ProductVariantRepository variantRepo;
    private final CustomerRepository customerRepo;
    private final SaleRepository saleRepo;
    private final ConfirmSale confirmSale;
    private final SaleTransactionService saleTransactionService;
    private final InvoiceNumberService invoiceNumberService;
    private final ApplicationEventPublisher eventPublisher;
    private final InvoiceContextFactory invoiceContextFactory;
    private final ExchangeRateRepository exchangeRateRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.tax.rate:0.16}")
    private BigDecimal taxRate;

    private static final int USD_SCALE = 6;
    private static final int VES_SCALE = 2;

    @Transactional
    @Override
    public SaleDTO registerSale(SaleDTO saleDTO, InventorySubtype inventorySubtype) {

        if (saleDTO == null || saleDTO.getItems() == null || saleDTO.getItems().isEmpty()) {
            throw new IllegalArgumentException("INVALID_SALE: EMPTY_ITEMS");
        }

        Customer customer = customerRepo.findById(saleDTO.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("CUSTOMER_NOT_FOUND"));

        String generatedInvoiceNumber = invoiceNumberService.nextInvoiceNumber().toString();

        if (saleRepo.existsByInvoiceNumber(generatedInvoiceNumber)) {
            throw new IllegalStateException("DUPLICATE_INVOICE_NUMBER");
        }

        ExchangeRate rateEntity = exchangeRateRepository
                .findTopByCurrencyCodeOrderByCreatedAtDesc(CurrencyCode.USD)
                .orElseThrow(() -> new IllegalArgumentException("USD_EXCHANGE_RATE_NOT_FOUND"));

        BigDecimal exchangeRate = rateEntity.getRate();
        if (exchangeRate == null || exchangeRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INVALID_EXCHANGE_RATE");
        }

        CurrencyCode saleCurrency = saleDTO.getCurrency() != null
                ? saleDTO.getCurrency()
                : CurrencyCode.USD;

        Sale sale = new Sale();
        sale.setInvoiceNumber(generatedInvoiceNumber);
        sale.setDate(LocalDate.now());
        sale.setReference(saleDTO.getReference());
        sale.setNote(saleDTO.getNote());
        sale.setStatus(DocumentStatus.DRAFT);
        sale.setSalePaymentType(saleDTO.getSaleType());
        sale.setCustomer(customer);
        sale.setItems(new ArrayList<>());
        sale.setCurrency(saleCurrency);
        sale.setExchangeRate(exchangeRate);

        BigDecimal subtotalUsd = BigDecimal.ZERO;
        BigDecimal taxUsd = BigDecimal.ZERO;
        BigDecimal totalUsd = BigDecimal.ZERO;
        BigDecimal totalDiscountUsd = BigDecimal.ZERO;

        BigDecimal subtotalVes = BigDecimal.ZERO;
        BigDecimal taxVes = BigDecimal.ZERO;
        BigDecimal totalVes = BigDecimal.ZERO;

        int line = 1;

        for (SaleItemDTO dto : saleDTO.getItems()) {

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = (dto.getVariantId() != null)
                    ? variantRepo.findById(dto.getVariantId())
                    .orElseThrow(() -> new IllegalArgumentException("VARIANT_NOT_FOUND"))
                    : null;

            BigDecimal quantity = safe(dto.getQuantity());
            BigDecimal unitPriceInput = safe(dto.getUnitPrice());
            BigDecimal discountInput = safe(dto.getDiscount());

            // Montos en la moneda de entrada
            BigDecimal grossInput = unitPriceInput.multiply(quantity);
            BigDecimal netInput = grossInput.subtract(discountInput);

            if (netInput.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("DISCOUNT_GREATER_THAN_TOTAL");
            }

            // Normalizar a USD
            BigDecimal grossUsd = toUsd(grossInput, saleCurrency, exchangeRate);
            BigDecimal discountUsd = toUsd(discountInput, saleCurrency, exchangeRate);
            BigDecimal netUsd = grossUsd.subtract(discountUsd);

            if (netUsd.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("DISCOUNT_GREATER_THAN_TOTAL");
            }

            BigDecimal taxAmountUsd = netUsd.multiply(taxRate).setScale(USD_SCALE, RoundingMode.HALF_UP);
            BigDecimal lineTotalUsd = netUsd.add(taxAmountUsd).setScale(USD_SCALE, RoundingMode.HALF_UP);

            // Snapshot VES desde USD
            BigDecimal grossVes = toVes(grossUsd, exchangeRate);
            BigDecimal discountVes = toVes(discountUsd, exchangeRate);
            BigDecimal netVes = grossVes.subtract(discountVes).setScale(VES_SCALE, RoundingMode.HALF_UP);
            BigDecimal taxAmountVes = netVes.multiply(taxRate).setScale(VES_SCALE, RoundingMode.HALF_UP);
            BigDecimal lineTotalVes = netVes.add(taxAmountVes).setScale(VES_SCALE, RoundingMode.HALF_UP);

            SaleItem item = new SaleItem();
            item.setProduct(product);
            item.setVariant(variant);
            item.setQuantity(quantity);

            // precio unitario de entrada
            item.setUnitPrice(unitPriceInput);
            item.setUnitOfMeasure(product.getUnitOfMeasure());
            item.setLineNumber(line);

            // USD base
            item.setBaseAmount(grossUsd.setScale(USD_SCALE, RoundingMode.HALF_UP));
            item.setDiscount(discountUsd.setScale(USD_SCALE, RoundingMode.HALF_UP));
            item.setTaxAmount(taxAmountUsd);
            item.setTotal(lineTotalUsd);

            // VES snapshot
            item.setBaseAmountVES(grossVes);
            item.setDiscountVES(discountVes);

            item.setTaxAmountVES(taxAmountVes);
            item.setTotalVES(lineTotalVes);

            item.setTaxRate(taxRate);
            item.setIsExempt(Boolean.FALSE);
            item.setSale(sale);

            sale.getItems().add(item);

            subtotalUsd = subtotalUsd.add(netUsd);
            taxUsd = taxUsd.add(taxAmountUsd);
            totalUsd = totalUsd.add(lineTotalUsd);
            totalDiscountUsd = totalDiscountUsd.add(discountUsd);

            subtotalVes = subtotalVes.add(netVes);
            taxVes = taxVes.add(taxAmountVes);
            totalVes = totalVes.add(lineTotalVes);

            line++;
        }

        // Cabecera en USD
        sale.setSubtotal(subtotalUsd.setScale(USD_SCALE, RoundingMode.HALF_UP));
        sale.setTaxAmount(taxUsd.setScale(USD_SCALE, RoundingMode.HALF_UP));
        sale.setTotal(totalUsd.setScale(USD_SCALE, RoundingMode.HALF_UP));
        sale.setTotalDiscount(totalDiscountUsd.setScale(USD_SCALE, RoundingMode.HALF_UP));

        sale.setExemptBase(BigDecimal.ZERO.setScale(USD_SCALE, RoundingMode.HALF_UP));
        sale.setTaxableBase16(subtotalUsd.setScale(USD_SCALE, RoundingMode.HALF_UP));

        // Cabecera en VES
        sale.setSubtotalVES(subtotalVes.setScale(VES_SCALE, RoundingMode.HALF_UP));
        sale.setTaxAmountVES(taxVes.setScale(VES_SCALE, RoundingMode.HALF_UP));
        sale.setTotalVES(totalVes.setScale(VES_SCALE, RoundingMode.HALF_UP));

        // Si tienes estos campos en la entidad, también déjalos consistentes
        sale.setGrandTotal(sale.getTotal());
        sale.setGrandTotalVES(sale.getTotalVES());

        Sale savedSale = saleRepo.saveAndFlush(sale);

        TransactionSummary summary = saleTransactionService.saveSaleTransactions(savedSale, saleDTO);

        confirmSale.confirmSale(
                savedSale.getId(),
                saleDTO.getReservationCode()
        );

        InvoiceRequestContext context = invoiceContextFactory.fromSale(savedSale, summary);

        eventPublisher.publishEvent(
                new SaleCompletedEvent(
                        savedSale.getId(),
                        summary.hasUsdTransaction(),
                        context
                )
        );

        return mapToDTO(savedSale);
    }

    private BigDecimal safe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    /**
     * Convierte desde la moneda de entrada hacia USD.
     * Asume que exchangeRate = VES por 1 USD.
     */
    private BigDecimal toUsd(BigDecimal amount, CurrencyCode currency, BigDecimal exchangeRate) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }

        if (currency == CurrencyCode.VES) {
            return amount.divide(exchangeRate, USD_SCALE, RoundingMode.HALF_UP);
        }

        return amount.setScale(USD_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Convierte USD a VES.
     */
    private BigDecimal toVes(BigDecimal usdAmount, BigDecimal exchangeRate) {
        if (usdAmount == null) {
            return BigDecimal.ZERO;
        }

        return usdAmount.multiply(exchangeRate).setScale(VES_SCALE, RoundingMode.HALF_UP);
    }

    private SaleDTO mapToDTO(Sale sale) {

        SaleDTO dto = new SaleDTO();

        dto.setId(sale.getId());
        dto.setInvoiceNumber(sale.getInvoiceNumber());

        dto.setCustomerId(
                sale.getCustomer() != null
                        ? sale.getCustomer().getId()
                        : null
        );

        dto.setSaleType(sale.getSalePaymentType());
        dto.setReference(sale.getReference());
        dto.setNote(sale.getNote());
        dto.setCurrency(sale.getCurrency());

        if (sale.getItems() != null) {
            dto.setItems(
                    sale.getItems()
                            .stream()
                            .map(item -> {
                                SaleItemDTO i = new SaleItemDTO();
                                i.setProductId(item.getProduct().getId());
                                i.setVariantId(item.getVariant() != null ? item.getVariant().getId() : null);
                                i.setQuantity(item.getQuantity());
                                i.setUnitPrice(item.getUnitPrice());
                                i.setDiscount(item.getDiscount());
                                i.setUnitOfMeasure(
                                        item.getUnitOfMeasure() != null
                                                ? item.getUnitOfMeasure().getName()
                                                : null
                                );
                                return i;
                            })
                            .toList()
            );
        }

        return dto;
    }
}