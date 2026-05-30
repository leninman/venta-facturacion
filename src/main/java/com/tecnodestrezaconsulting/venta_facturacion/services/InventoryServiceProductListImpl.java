package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/*@Service
@RequiredArgsConstructor
public class InventoryServiceProductListImpl implements IInventoryServiceProductList {

    private static final Logger log =
            LoggerFactory.getLogger(InventoryServiceProductListImpl.class);

    private static final String TYPE_ENTRY = "ENTRY";
    private static final String TYPE_EXIT = "EXIT";

    private final InventoryMovementRepository movementRepo;
    private final InventoryReservationDetailRepository reservationDetailRepo;
    private final InventoryReservationRepository reservationRepo;
    private final ProductRepository productRepo;
    private final ProductVariantRepository_preli variantRepo;
    private final SaleRepository saleRepo;
    private final ReasonRepository reasonRepo;
    private final InventoryReasonRepository inventoryReasonRepo;
    private final PurchaseRepository purchaseRepo;


    @PersistenceContext
    private EntityManager entityManager;

    // =========================================================
    // ENTRY
    // =========================================================
    @Override
    @Transactional
    public void registerInventoryEntry(List<InventoryEntryDTO> entries, InventorySubtype subtype, Long purchaseId) {


        validate(entries);

        for (InventoryEntryDTO dto : entries) {

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = resolveVariant(dto.getVariantId());
            UnitOfMeasure uom = requireUom(product);

            BigDecimal qty = dto.getQuantity().multiply(uom.getConversionFactor());

            System.out.println("UOM factor: " + uom.getConversionFactor());
            System.out.println("Quantity (converted): " + qty);

            InventoryMovement m = new InventoryMovement();

            m.setPurchase(
                    purchaseId != null
                            ? entityManager.getReference(Purchase.class, purchaseId)
                            : null
            );
            m.setProduct(product);
            m.setVariant(variant);
            m.setType(TYPE_ENTRY);
            m.setSubtype(subtype == null ? InventorySubtype.INVENTORY_LOAD : subtype);
            m.setQuantity(qty);
            m.setUnitCost(dto.getUnitCost());
            m.setTotalCost(qty.multiply(dto.getUnitCost()));
            m.setReference(
                    dto.getReference() != null && !dto.getReference().isBlank()
                            ? dto.getReference()
                            : "ENT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
            );

            m.setDate(LocalDate.now());
            m.setTimeStamp(LocalDateTime.now());
            InventoryReason reason = reasonRepo.findById(dto.getReasonId())
                    .orElseThrow(() -> new IllegalArgumentException("REASON_NOT_FOUND"));

            m.setReason(reason);
            m.setStatus(dto.getStatus());
            movementRepo.save(m);
        }
    }

    // =========================================================
    // MANUAL LOAD
    // =========================================================
    @Override
    @Transactional
    public void registerManualInventoryLoad(List<ManualInventoryLoadDTO> entries) {

        validate(entries);

        List<InventoryEntryDTO> converted = new ArrayList<>();

        for (ManualInventoryLoadDTO dto : entries) {
            InventoryEntryDTO e = new InventoryEntryDTO();
            e.setProductId(dto.getProductId());
            e.setVariantId(dto.getVariantId());
            e.setQuantity(dto.getQuantity());
            e.setUnitCost(dto.getUnitCost());
            e.setReference("MANUAL_LOAD");
            e.setSubtype(InventorySubtype.MANUAL_ADJUSTMENT);
            converted.add(e);
        }


        registerInventoryEntry(converted, InventorySubtype.MANUAL_ADJUSTMENT, null);
    }

    // =========================================================
    // ADJUSTMENT (CORRECTO: ENTRY/EXIT LOGIC)
    // =========================================================
    @Override
    @Transactional
    public void registerInventoryAdjustment(List<InventoryAdjustmentDTO> adjustments) {

        validate(adjustments);

        for (InventoryAdjustmentDTO dto : adjustments) {

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = resolveVariant(dto.getVariantId());
            UnitOfMeasure uom = requireUom(product);

            BigDecimal qty = dto.getQuantity().multiply(uom.getConversionFactor());

            InventoryMovement m = new InventoryMovement();
            m.setProduct(product);
            m.setVariant(variant);

            // FIX: ajuste real debe ser entrada o salida
            m.setType(qty.compareTo(BigDecimal.ZERO) >= 0 ? TYPE_ENTRY : TYPE_EXIT);
            m.setSubtype(InventorySubtype.MANUAL_ADJUSTMENT);
            m.setQuantity(qty.abs());
            m.setUnitCost(dto.getUnitCost());
            m.setTotalCost(qty.abs().multiply(dto.getUnitCost()));
            m.setReference(dto.getReference() != null ? dto.getReference() : "ADJUSTMENT");
            m.setTimeStamp(LocalDateTime.now());
            m.setDate(LocalDate.now());
            InventoryReason reason = inventoryReasonRepo.findById(dto.getReasonId())
                    .orElseThrow(() -> new EntityNotFoundException("REASON_NOT_FOUND"));

            m.setReason(reason);
            m.setStatus(dto.getStatus());

            m.setPurchase(
                    dto.getSourceDocumentId() != null
                            ? purchaseRepo.getReferenceById(dto.getSourceDocumentId())
                            : null
            );

            movementRepo.save(m);
        }
    }


    @Override
    @Transactional
    public void reserveInventory(List<InventoryReservationReqDTO> requests) {

        // =====================================================
        // 🔥 VALIDACIÓN BASE DEL REQUEST
        // =====================================================
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("REQUEST_EMPTY");
        }

        validate(requests);

        for (InventoryReservationReqDTO request : requests) {

            // =====================================================
            // 🔥 VALIDACIÓN CRÍTICA: PRODUCTO
            // =====================================================
            if (request.getProductId() == null) {
                throw new IllegalArgumentException("PRODUCT_ID_NULL");
            }

            Product product = productRepo.findById(request.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            // =====================================================
            // 🔥 SALE OPCIONAL (FLUJO ERP)
            // =====================================================
            Sale sale = null;

            if (request.getSaleId() != null) {
                sale = saleRepo.findById(request.getSaleId())
                        .orElseThrow(() -> new EntityNotFoundException("SALE_NOT_FOUND"));
            }

            // =====================================================
            // 🔥 VALIDACIÓN CRÍTICA: VARIANTS
            // =====================================================
            if (request.getVariants() == null || request.getVariants().isEmpty()) {
                throw new IllegalArgumentException("VARIANTS_EMPTY");
            }

            UnitOfMeasure uom = requireUom(product);

            for (InventoryReservationReqDTO.VariantReservation v : request.getVariants()) {

                // =====================================================
                // 🔥 ESTA ES LA VALIDACIÓN QUE TE FALTABA
                // =====================================================
                if (v.getVariantId() == null) {
                    throw new IllegalArgumentException("VARIANT_ID_NULL");
                }

                if (v.getReservedUnits() == null || v.getReservedUnits().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("INVALID_RESERVED_UNITS");
                }

                ProductVariant variant = resolveVariant(v.getVariantId());

                BigDecimal qty = v.getReservedUnits()
                        .multiply(uom.getConversionFactor());

                lock(product.getId());
                reservationRepo.lockActiveByProduct(product.getId());

                AllocationResult allocation =
                        allocate(
                                product.getId(),
                                variant.getId(),
                                qty
                        );

                if (allocation.remaining.compareTo(BigDecimal.ZERO) > 0) {
                    throw new IllegalStateException("INSUFFICIENT_STOCK");
                }

                InventoryReservation r = new InventoryReservation();

                // =====================================================
                // 🔥 SALE PUEDE SER NULL (RESERVA PURA)
                // =====================================================
                //r.setSale(sale);

                r.setProduct(product);
                r.setVariant(variant);
                r.setReservedQuantity(qty);
                r.setStatus(ReservationStatus.RESERVED);
                r.setReservationDate(LocalDate.now());

                r = reservationRepo.save(r);

                for (FifoAllocation a : allocation.allocations) {

                    System.out.println(">> Creating EXIT movement");
                    System.out.println("Entry ID: " + a.entry.getId());
                    System.out.println("Qty allocated: " + a.qty);
                    System.out.println("Unit cost: " + a.entry.getUnitCost());

                    InventoryReservationDetail d = new InventoryReservationDetail();
                    d.setReservation(r);
                    d.setEntry(a.entry);
                    d.setReservedQuantity(a.qty);
                    d.setConsumedQuantity(BigDecimal.ZERO);
                    d.setFullyConsumed(false);

                    reservationDetailRepo.save(d);
                }
            }
        }
    }

    // =========================================================
    // CONFIRM / CANCEL (OK)
    // =========================================================
    @Override
    @Transactional
    public void confirmReservation(List<Long> ids) {

        validate(ids);

        for (Long id : ids) {

            InventoryReservation r = reservationRepo.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("RESERVATION_NOT_FOUND"));

            if (r.getStatus() == ReservationStatus.CONFIRMED ||
                    r.getStatus() == ReservationStatus.USED) continue;

            r.setStatus(ReservationStatus.CONFIRMED);
            reservationRepo.save(r);
        }
    }

    @Override
    @Transactional
    public void cancelReservation(List<Long> ids) {

        validate(ids);

        for (Long id : ids) {

            InventoryReservation r = reservationRepo.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("RESERVATION_NOT_FOUND"));

            // ❌ ya usada en proceso final
            if (r.getStatus() == ReservationStatus.USED) {
                throw new IllegalStateException("RESERVATION_ALREADY_USED");
                 }

            if (r.getStatus() == ReservationStatus.CONSUMED
                    || r.getStatus() == ReservationStatus.CLOSED) {
                throw new IllegalStateException("RESERVATION_ALREADY_USED");
            }



            // ❌ ya consumida parcialmente (FIFO exit generado)
            if (r.getDetails() != null &&
                    r.getDetails().stream()
                            .anyMatch(d -> d.getConsumedQuantity() != null &&
                                    d.getConsumedQuantity().compareTo(BigDecimal.ZERO) > 0)) {
                throw new IllegalStateException("RESERVATION_ALREADY_CONSUMED");
            }

            // ❌ opcional: solo permitir cancelar RESERVED
            if (r.getStatus() != ReservationStatus.RESERVED) {
                throw new IllegalStateException("INVALID_RESERVATION_STATE");
            }

            r.setStatus(ReservationStatus.CANCELLED);
            reservationRepo.save(r);
        }
    }

    // =========================================================
    // EXIT FIFO (OK)
    // =========================================================
    @Override
    @Transactional
    public void registerInventoryExitFIFO(List<InventoryExitDTO> items) {

        System.out.println("=== REGISTER INVENTORY EXIT FIFO ===");
        System.out.println("Items size: " + items.size());

        validate(items);

        for (InventoryExitDTO dto : items) {

            System.out.println("\n--- ITEM ---");
            System.out.println("ProductId: " + dto.getProductId());
            System.out.println("VariantId: " + dto.getVariantId());
            System.out.println("Quantity (raw): " + dto.getQuantity());

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = resolveVariant(dto.getVariantId());
            UnitOfMeasure uom = requireUom(product);

            BigDecimal qty = dto.getQuantity().multiply(uom.getConversionFactor());

            lock(product.getId());

            AllocationResult allocation =
                    allocate(product.getId(),
                            variant != null ? variant.getId() : null,
                            qty);

            if (allocation.remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK");
            }

            for (FifoAllocation a : allocation.allocations) {

                InventoryReservation reservation = null;
                System.out.println("Dto.getReservationId: " + dto.getReservationId());

                if (dto.getReservationId() != null) {
                    reservation = reservationRepo.findById(dto.getReservationId())
                            .orElse(null);
                }

                if (reservation == null && a.entry.getReservation() != null) {
                    reservation = a.entry.getReservation();
                }

                InventoryMovement exit = new InventoryMovement();
                exit.setProduct(product);
                exit.setVariant(a.entry.getVariant());
                exit.setType(TYPE_EXIT);
                exit.setSubtype(InventorySubtype.SALE);
                exit.setQuantity(a.qty.negate());
                exit.setUnitCost(a.entry.getUnitCost());
                exit.setTotalCost(a.qty.multiply(a.entry.getUnitCost()).negate());
                exit.setReference(dto.getReference());
                exit.setSourceEntry(a.entry);
                exit.setDate(LocalDate.now());
                exit.setTimeStamp(LocalDateTime.now());

                exit.setSale(dto.getSaleId() != null
                        ? saleRepo.getReferenceById(dto.getSaleId())
                        : null);

                exit.setReason(dto.getReasonId() != null
                        ? reasonRepo.getReferenceById(dto.getReasonId())
                        : null);

                exit.setStatus(InventoryStatus.CONSUMED);

                exit.setReservation(reservation);

                movementRepo.save(exit);

                if (reservation != null) {
                    InventoryReservationDetail detail =
                            reservationDetailRepo.findDetail(
                                    reservation.getId(),
                                    a.entry.getId()
                            ).orElse(null);

                    if (detail != null) {
                        BigDecimal reserved = detail.getReservedQuantity() == null
                                ? BigDecimal.ZERO
                                : detail.getReservedQuantity();

                        BigDecimal consumed = detail.getConsumedQuantity() == null
                                ? BigDecimal.ZERO
                                : detail.getConsumedQuantity();

                        BigDecimal newDetailConsumed = consumed.add(a.qty);

                        if (newDetailConsumed.compareTo(reserved) > 0) {
                            throw new IllegalStateException("OVER_CONSUMPTION_RESERVATION_DETAIL");
                        }

                        detail.setConsumedQuantity(newDetailConsumed);
                        detail.setFullyConsumed(newDetailConsumed.compareTo(reserved) >= 0);

                        reservationDetailRepo.save(detail);

                        boolean allConsumed = reservation.getDetails().stream()
                                .allMatch(d -> Boolean.TRUE.equals(d.getFullyConsumed()));

                        if (allConsumed) {

                            reservation.setStatus(ReservationStatus.CLOSED);
                            reservation.setUsedAt(LocalDate.now());

                        } else {

                            boolean hasConsumption = reservation.getDetails().stream()
                                    .anyMatch(d ->
                                            d.getConsumedQuantity() != null &&
                                                    d.getConsumedQuantity().compareTo(BigDecimal.ZERO) > 0
                                    );

                            if (hasConsumption) {
                                reservation.setStatus(ReservationStatus.CONSUMED);
                            } else {
                                reservation.setStatus(ReservationStatus.RESERVED);
                            }
                        }

                        reservationRepo.save(reservation);
                    }
                }

                InventoryMovement managedEntry = movementRepo.findById(a.entry.getId())
                        .orElseThrow(() -> new IllegalStateException("ENTRY_NOT_FOUND"));

                BigDecimal currentConsumed = managedEntry.getConsumedQuantity() != null
                        ? managedEntry.getConsumedQuantity()
                        : BigDecimal.ZERO;

                BigDecimal newConsumed = currentConsumed.add(a.qty);

                if (newConsumed.compareTo(managedEntry.getQuantity()) > 0) {
                    throw new IllegalStateException("OVER_CONSUMPTION_FIFO");
                }

                managedEntry.setConsumedQuantity(newConsumed);
            }
        }
    }



    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAvailableStock(Long productId, Long variantId) {

        BigDecimal stock = movementRepo.findAvailableEntriesFIFOReal(productId, variantId)
                .stream()
                .map(e -> {
                    BigDecimal consumed = e.getConsumedQuantity() != null
                            ? e.getConsumedQuantity()
                            : BigDecimal.ZERO;
                    return e.getQuantity().subtract(consumed);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal reserved = reservationDetailRepo.sumReservedByProduct(
                productId,
                variantId,
                List.of(ReservationStatus.RESERVED,
                        ReservationStatus.CONFIRMED,
                        ReservationStatus.PARTIALLY_USED,
                        ReservationStatus.CONSUMED
                )
        );

        System.out.println("RESERVADO: " + reserved);
        System.out.println("STOCK: " + stock);

        return stock.subtract(reserved);
    }


    // =========================================================
    // FIFO ENGINE (CORRECTO)
    // =========================================================


    private AllocationResult allocate(Long productId, Long variantId, BigDecimal qty) {

        System.out.println("\n=== ALLOCATE START ===");
        System.out.println("ProductId=" + productId + " VariantId=" + variantId + " Qty=" + qty);


        List<InventoryMovement> entries =
                movementRepo.findEntriesFIFOForUpdate(productId, variantId);

        System.out.println("Entries found: " + entries.size());

        BigDecimal remaining = qty;
        List<FifoAllocation> list = new ArrayList<>();

        for (InventoryMovement e : entries) {

            System.out.println("\n--- ENTRY CHECK ---");
            System.out.println("ENTRY ID: " + e.getId());
            System.out.println("ENTRY QTY: " + e.getQuantity());

            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Remaining is 0, breaking loop");
                break;
            }

            BigDecimal used = movementRepo.sumExitsByEntry(e.getId());

            System.out.println("USED (from DB): " + used);

            BigDecimal available = e.getQuantity()
                    .subtract(used)
                    .max(BigDecimal.ZERO);

            System.out.println("AVAILABLE: " + available);
            System.out.println("REMAINING BEFORE: " + remaining);

            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("ENTRY SKIPPED (no stock)");
                continue;
            }

            BigDecimal take = available.min(remaining);

            System.out.println("TAKE: " + take);

            list.add(new FifoAllocation(e, take));
            remaining = remaining.subtract(take);

            System.out.println("REMAINING AFTER: " + remaining);
        }

        System.out.println("\n=== ALLOCATE END ===");
        System.out.println("Allocations: " + list.size());
        System.out.println("Remaining final: " + remaining);

        return new AllocationResult(list, remaining);
    }

    // =========================================================
    // HELPERS
    // =========================================================
    private void validate(List<?> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("EMPTY_REQUEST");
        }
    }

    private ProductVariant resolveVariant(Long id) {
        if (id == null) return null;
        return variantRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("VARIANT_NOT_FOUND"));
    }

    private UnitOfMeasure requireUom(Product p) {


        if (p.getUnitOfMeasure() == null || p.getUnitOfMeasure().getConversionFactor() == null) {
            throw new IllegalStateException("INVALID_UOM");
        }
        return p.getUnitOfMeasure();
    }

    private void lock(Long productId) {
        movementRepo.lockByProduct(productId);
    }

    // =========================================================
    // INNER
    // =========================================================
    private static class FifoAllocation {
        InventoryMovement entry;
        BigDecimal qty;

        FifoAllocation(InventoryMovement e, BigDecimal q) {
            this.entry = e;
            this.qty = q;
        }
    }

    private static class AllocationResult {
        List<FifoAllocation> allocations;
        BigDecimal remaining;

        AllocationResult(List<FifoAllocation> a, BigDecimal r) {
            this.allocations = a;
            this.remaining = r;
        }
    }



    @Override
    @Transactional
    public void createExitFromReservation(
            InventoryMovement entry,
            BigDecimal quantity,
            String reference,
            Sale sale,
            InventoryReservation reservation,
            Long reasonId) {

        System.out.println("\n=== createExitFromReservation START ===");

        if (entry == null) {
            System.out.println("❌ ENTRY_NULL");
            throw new IllegalArgumentException("ENTRY_NULL");
        }

        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ INVALID_QUANTITY");
            throw new IllegalArgumentException("INVALID_QUANTITY");
        }

        System.out.println("ENTRY ID (input): " + entry.getId());
        System.out.println("INPUT quantity: " + quantity);

        Product product = entry.getProduct();
        ProductVariant variant = entry.getVariant();

        // 🔥 FORZAR ESTADO REAL DE BD (IMPORTANTE)
        InventoryMovement managedEntry = movementRepo.findByIdForUpdate(entry.getId())
                .orElseThrow(() -> new IllegalStateException("ENTRY_NOT_FOUND"));

        System.out.println("ENTRY DB ID: " + managedEntry.getId());
        System.out.println("Entry quantity: " + managedEntry.getQuantity());
        System.out.println("Entry consumed (DB): " + managedEntry.getConsumedQuantity());

        BigDecimal currentConsumed = managedEntry.getConsumedQuantity() != null
                ? managedEntry.getConsumedQuantity()
                : BigDecimal.ZERO;

        BigDecimal newConsumed = currentConsumed.add(quantity);

        System.out.println("Current consumed: " + currentConsumed);
        System.out.println("New consumed: " + newConsumed);

        if (newConsumed.compareTo(managedEntry.getQuantity()) > 0) {
            System.out.println("❌ OVER_CONSUMPTION_FIFO");
            throw new IllegalStateException("OVER_CONSUMPTION_FIFO");
        }

        // =========================================================
        // EXIT
        // =========================================================
        InventoryMovement exit = new InventoryMovement();
        exit.setProduct(product);
        exit.setVariant(variant);
        exit.setType(TYPE_EXIT);
        exit.setSubtype(InventorySubtype.SALE);
        exit.setQuantity(quantity.negate());
        exit.setUnitCost(managedEntry.getUnitCost());
        exit.setTotalCost(quantity.multiply(managedEntry.getUnitCost()).negate());
        exit.setReference(reference != null ? reference : "RESERVATION_EXIT");
        exit.setStatus(InventoryStatus.CONSUMED);

        // 🔥 IMPORTANTE: SIEMPRE USAR MANAGED ENTRY (NO EL INPUT)
        exit.setSourceEntry(managedEntry);


        exit.setSale(sale);

        exit.setReservation(
                reservation != null && reservation.getId() != null
                        ? entityManager.getReference(InventoryReservation.class, reservation.getId())
                        : null
        );

        exit.setReason(
                reasonId != null
                        ? entityManager.getReference(InventoryReason.class, reasonId)
                        : null
        );

        exit.setTimeStamp(LocalDateTime.now());
        exit.setDate(LocalDate.now());

        System.out.println("Saving EXIT...");
        movementRepo.save(exit);
        System.out.println("EXIT SAVED");

        // =========================================================
        // UPDATE ENTRY (OBLIGATORIO, NO OPCIONAL)
        // =========================================================
        managedEntry.setConsumedQuantity(newConsumed);

        movementRepo.save(managedEntry);

        System.out.println("ENTRY UPDATED consumed=" + newConsumed);

        movementRepo.flush();

        System.out.println("=== createExitFromReservation END ===");
    }

    private void validateReservationMatchesSale(InventoryReservation reservation, Sale sale) {

        boolean match = sale.getItems().stream()
                .anyMatch(item ->
                        item.getProduct().getId().equals(reservation.getProduct().getId())
                );

        if (!match) {
            throw new IllegalStateException("RESERVATION_SALE_MISMATCH");
        }

        if (reservation.getReservedQuantity() == null ||
                reservation.getReservedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("INVALID_RESERVED_QUANTITY");
        }
    }

    @Transactional
    public void registerManualExitFIFO(List<ManualInventoryExitReqDTO> request) {

        if (request == null || request.isEmpty()) {
            throw new IllegalArgumentException("EMPTY_REQUEST");
        }

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        for (ManualInventoryExitReqDTO dto : request) {

            if (dto.getQuantity() == null || dto.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("INVALID_QUANTITY");
            }

            if (dto.getProductId() == null) {
                throw new IllegalArgumentException("PRODUCT_NOT_FOUND");
            }

            if (dto.getVariantId() == null) {
                throw new IllegalArgumentException("VARIANT_NOT_FOUND");
            }

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = variantRepo.findById(dto.getVariantId())
                    .orElseThrow(() -> new IllegalArgumentException("VARIANT_NOT_FOUND"));

            BigDecimal qtyToConsume = dto.getQuantity();

            // =====================================================
            // 1. VALIDAR STOCK DISPONIBLE
            // =====================================================
            BigDecimal available = getAvailableStock(product.getId(), variant.getId());

            if (available.compareTo(qtyToConsume) < 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK");
            }

            // =====================================================
            // 2. BLOQUEO FIFO
            // =====================================================
            movementRepo.lockByProduct(product.getId());

            List<InventoryMovement> fifo = movementRepo.findAvailableStockFIFO(
                    product.getId(),
                    variant.getId()
            );

            BigDecimal remaining = qtyToConsume;

            // =====================================================
            // 3. CONSUMO FIFO
            // =====================================================
            for (InventoryMovement entry : fifo) {

                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal availableQty = entry.getAvailableQuantity();
                if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal used = remaining.min(availableQty);

                InventoryMovement exit = new InventoryMovement();
                exit.setProduct(product);
                exit.setVariant(variant);

                // Se guarda negativo, como quieres en inventario
                exit.setQuantity(used.negate());
                exit.setUnitCost(entry.getUnitCost());
                exit.setTotalCost(entry.getUnitCost().multiply(used).negate());

                exit.setType(InventoryType.EXIT.name());
                exit.setSubtype(dto.getSubtype() != null
                        ? dto.getSubtype()
                        : InventorySubtype.MANUAL_ADJUSTMENT);

                exit.setReference(
                        dto.getReference() != null && !dto.getReference().isBlank()
                                ? dto.getReference()
                                : "OUT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                );

                InventoryReason reason = reasonRepo.findById(dto.getReasonId())
                        .orElseThrow(() -> new IllegalArgumentException("REASON_NOT_FOUND"));

                exit.setReason(reason);
                exit.setDate(today);
                exit.setTimeStamp(now);
                exit.setSourceEntry(entry);

                movementRepo.save(exit);

                // =================================================
                // 4. MARCAR CONSUMO EN LA CAPA, COMO EN dispatchSale
                // =================================================
                BigDecimal newConsumed = entry.getConsumedQuantity() == null
                        ? used
                        : entry.getConsumedQuantity().add(used);

                if (newConsumed.compareTo(entry.getQuantity()) > 0) {
                    newConsumed = entry.getQuantity();
                }

                entry.setConsumedQuantity(newConsumed);

                 movementRepo.save(entry);

                remaining = remaining.subtract(used);
            }

            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalStateException("FIFO_INSUFFICIENT");
            }
        }
    }
}*/

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryServiceProductListImpl implements IInventoryServiceProductList {

    private static final String TYPE_ENTRY = "ENTRY";
    private static final String TYPE_EXIT = "EXIT";

    private final InventoryMovementRepository movementRepo;
    private final InventoryReservationRepository reservationRepo;
    private final InventoryReservationDetailRepository reservationDetailRepo;
    private final InventoryReservationConsumptionRepository reservationConsumptionRepo;

    private final ProductRepository productRepo;
    private final ProductVariantRepository_preli variantRepo;
    private final SaleRepository saleRepo;
    private final ReasonRepository reasonRepo;
    private final InventoryReasonRepository inventoryReasonRepo;
    private final PurchaseRepository purchaseRepo;

    @PersistenceContext
    private EntityManager entityManager;

    // =========================================================
    // ENTRY
    // =========================================================
    @Override
    @Transactional
    public void registerInventoryEntry(List<InventoryEntryDTO> entries,
                                       InventorySubtype subtype,
                                       Long purchaseId) {

        validate(entries);

        for (InventoryEntryDTO dto : entries) {

            if (dto.getProductId() == null) {
                throw new IllegalArgumentException("PRODUCT_NOT_FOUND");
            }

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = resolveVariant(dto.getVariantId());
            UnitOfMeasure uom = requireUom(product);

            if (dto.getQuantity() == null) {
                throw new IllegalArgumentException("INVALID_QUANTITY");
            }

            BigDecimal qty = dto.getQuantity().multiply(uom.getConversionFactor());

            InventoryMovement m = new InventoryMovement();
            m.setPurchase(
                    purchaseId != null
                            ? entityManager.getReference(Purchase.class, purchaseId)
                            : null
            );
            m.setProduct(product);
            m.setVariant(variant);
            m.setType(TYPE_ENTRY);
            m.setSubtype(subtype == null ? InventorySubtype.INVENTORY_LOAD : subtype);
            m.setQuantity(qty);
            m.setUnitCost(dto.getUnitCost());
            m.setTotalCost(qty.multiply(dto.getUnitCost()));
            m.setReference(
                    dto.getReference() != null && !dto.getReference().isBlank()
                            ? dto.getReference()
                            : "ENT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
            );

            m.setDate(LocalDate.now());
            m.setTimeStamp(LocalDateTime.now());

            InventoryReason reason = reasonRepo.findById(dto.getReasonId())
                    .orElseThrow(() -> new IllegalArgumentException("REASON_NOT_FOUND"));

            m.setReason(reason);
            m.setStatus(dto.getStatus());

            movementRepo.save(m);
        }
    }

    // =========================================================
    // MANUAL LOAD
    // =========================================================
    @Override
    @Transactional
    public void registerManualInventoryLoad(List<ManualInventoryLoadDTO> entries) {

        validate(entries);

        List<InventoryEntryDTO> converted = new ArrayList<>();

        for (ManualInventoryLoadDTO dto : entries) {
            InventoryEntryDTO e = new InventoryEntryDTO();
            e.setProductId(dto.getProductId());
            e.setVariantId(dto.getVariantId());
            e.setQuantity(dto.getQuantity());
            e.setUnitCost(dto.getUnitCost());
            e.setReference("MANUAL_LOAD");
            e.setSubtype(InventorySubtype.MANUAL_ADJUSTMENT);
            converted.add(e);
        }

        registerInventoryEntry(converted, InventorySubtype.MANUAL_ADJUSTMENT, null);
    }

    // =========================================================
    // ADJUSTMENT
    // =========================================================
    @Override
    @Transactional
    public void registerInventoryAdjustment(List<InventoryAdjustmentDTO> adjustments) {

        validate(adjustments);

        for (InventoryAdjustmentDTO dto : adjustments) {

            if (dto.getProductId() == null) {
                throw new EntityNotFoundException("PRODUCT_NOT_FOUND");
            }

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = resolveVariant(dto.getVariantId());
            UnitOfMeasure uom = requireUom(product);

            if (dto.getQuantity() == null) {
                throw new IllegalArgumentException("INVALID_QUANTITY");
            }

            BigDecimal qty = dto.getQuantity().multiply(uom.getConversionFactor());

            InventoryMovement m = new InventoryMovement();
            m.setProduct(product);
            m.setVariant(variant);

            m.setType(qty.compareTo(BigDecimal.ZERO) >= 0 ? TYPE_ENTRY : TYPE_EXIT);
            m.setSubtype(InventorySubtype.MANUAL_ADJUSTMENT);
            m.setQuantity(qty.abs());
            m.setUnitCost(dto.getUnitCost());
            m.setTotalCost(qty.abs().multiply(dto.getUnitCost()));
            m.setReference(dto.getReference() != null ? dto.getReference() : "ADJUSTMENT");
            m.setTimeStamp(LocalDateTime.now());
            m.setDate(LocalDate.now());

            InventoryReason reason = inventoryReasonRepo.findById(dto.getReasonId())
                    .orElseThrow(() -> new EntityNotFoundException("REASON_NOT_FOUND"));

            m.setReason(reason);
            m.setStatus(dto.getStatus());

            m.setPurchase(
                    dto.getSourceDocumentId() != null
                            ? purchaseRepo.getReferenceById(dto.getSourceDocumentId())
                            : null
            );

            movementRepo.save(m);
        }
    }

    // =========================================================
    // RESERVATION
    // =========================================================
    @Override
    @Transactional
    public void reserveInventory(List<InventoryReservationReqDTO> requests) {

        validate(requests);

        for (InventoryReservationReqDTO request : requests) {

            if (request.getProductId() == null) {
                throw new IllegalArgumentException("PRODUCT_ID_NULL");
            }

            if (request.getVariants() == null || request.getVariants().isEmpty()) {
                throw new IllegalArgumentException("VARIANTS_EMPTY");
            }

            Product product = productRepo.findById(request.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            UnitOfMeasure uom = requireUom(product);

            for (InventoryReservationReqDTO.VariantReservation v : request.getVariants()) {

                if (v.getVariantId() == null) {
                    throw new IllegalArgumentException("VARIANT_ID_NULL");
                }

                if (v.getReservedUnits() == null || v.getReservedUnits().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("INVALID_RESERVED_UNITS");
                }

                ProductVariant variant = resolveVariant(v.getVariantId());

                BigDecimal qty = v.getReservedUnits().multiply(uom.getConversionFactor());

                lock(product.getId());
                //reservationRepo.lockActiveByProduct(product.getId());
                reservationRepo.lockActiveByProduct(product.getId(), variant.getId());

                AllocationResult allocation =
                        allocate(product.getId(), variant.getId(), qty);

                if (allocation.remaining.compareTo(BigDecimal.ZERO) > 0) {
                    throw new IllegalStateException("INSUFFICIENT_STOCK");
                }

                InventoryReservation r = new InventoryReservation();
                r.setProduct(product);
                r.setVariant(variant);
                r.setReservedQuantity(qty);
                r.setStatus(ReservationStatus.RESERVED);
                r.setReservationDate(LocalDate.now());

                r = reservationRepo.save(r);

                for (FifoAllocation a : allocation.allocations) {

                    InventoryReservationDetail d = new InventoryReservationDetail();
                    d.setReservation(r);
                    d.setEntry(a.entry);
                    d.setReservedQuantity(a.qty);
                    d.setConsumedQuantity(BigDecimal.ZERO);
                    d.setFullyConsumed(false);

                    reservationDetailRepo.save(d);
                }
            }
        }
    }

    // =========================================================
    // CONFIRM RESERVATION
    // =========================================================
    @Override
    @Transactional
    public void confirmReservation(List<Long> reservationIds) {

        validate(reservationIds);

        for (Long id : reservationIds) {

            InventoryReservation r = reservationRepo.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("RESERVATION_NOT_FOUND"));

            if (r.getStatus() == ReservationStatus.CANCELLED
                    || r.getStatus() == ReservationStatus.CLOSED) {
                throw new IllegalStateException("RESERVATION_NOT_AVAILABLE");
            }

            if (r.getStatus() == ReservationStatus.CONFIRMED
                    || r.getStatus() == ReservationStatus.USED) {
                continue;
            }

            r.setStatus(ReservationStatus.CONFIRMED);
            reservationRepo.save(r);
        }
    }

    // =========================================================
    // CANCEL RESERVATION
    // =========================================================
    @Override
    @Transactional
    public void cancelReservation(List<Long> ids) {

        validate(ids);

        for (Long id : ids) {

            InventoryReservation r = reservationRepo.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("RESERVATION_NOT_FOUND"));

            if (r.getStatus() == ReservationStatus.USED) {
                throw new IllegalStateException("RESERVATION_ALREADY_USED");
            }

            if (r.getStatus() == ReservationStatus.CONSUMED
                    || r.getStatus() == ReservationStatus.CLOSED) {
                throw new IllegalStateException("RESERVATION_ALREADY_USED");
            }

            if (r.getDetails() != null &&
                    r.getDetails().stream()
                            .anyMatch(d -> d.getConsumedQuantity() != null &&
                                    d.getConsumedQuantity().compareTo(BigDecimal.ZERO) > 0)) {
                throw new IllegalStateException("RESERVATION_ALREADY_CONSUMED");
            }

            boolean hasConsumption =
                    reservationConsumptionRepo.existsByReservationId(id);

            if (hasConsumption) {
                throw new IllegalStateException("RESERVATION_ALREADY_HAS_SALE");
            }

            if (r.getStatus() != ReservationStatus.RESERVED) {
                throw new IllegalStateException("INVALID_RESERVATION_STATE");
            }

            r.setStatus(ReservationStatus.CANCELLED);
            reservationRepo.save(r);
        }
    }

    // =========================================================
    // EXIT FIFO
    // =========================================================
    @Override
    @Transactional
    public void registerInventoryExitFIFO(List<InventoryExitDTO> items) {

        validate(items);

        for (InventoryExitDTO dto : items) {

            if (dto.getProductId() == null) {
                throw new IllegalArgumentException("PRODUCT_NOT_FOUND");
            }

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = resolveVariant(dto.getVariantId());
            UnitOfMeasure uom = requireUom(product);

            if (dto.getQuantity() == null) {
                throw new IllegalArgumentException("INVALID_QUANTITY");
            }

            BigDecimal qty = dto.getQuantity().multiply(uom.getConversionFactor());

            lock(product.getId());

            AllocationResult allocation =
                    allocate(product.getId(),
                            variant != null ? variant.getId() : null,
                            qty);

            if (allocation.remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK");
            }

            Sale sale = null;
            if (dto.getSaleId() != null) {
                sale = saleRepo.findById(dto.getSaleId())
                        .orElseThrow(() -> new EntityNotFoundException("SALE_NOT_FOUND"));
            }

            for (FifoAllocation a : allocation.allocations) {

                InventoryReservation reservation = null;

                if (dto.getReservationId() != null) {
                    reservation = reservationRepo.findById(dto.getReservationId())
                            .orElse(null);
                }

                if (reservation == null && a.entry.getReservation() != null) {
                    reservation = reservationRepo.findById(a.entry.getReservation().getId())
                            .orElse(a.entry.getReservation());
                }

                InventoryMovement exit = new InventoryMovement();
                exit.setProduct(product);
                exit.setVariant(a.entry.getVariant());
                exit.setType(TYPE_EXIT);
                exit.setSubtype(InventorySubtype.SALE);
                exit.setQuantity(a.qty.negate());
                exit.setUnitCost(a.entry.getUnitCost());
                exit.setTotalCost(a.qty.multiply(a.entry.getUnitCost()).negate());
                exit.setReference(dto.getReference());
                exit.setSourceEntry(a.entry);
                exit.setDate(LocalDate.now());
                exit.setTimeStamp(LocalDateTime.now());
                exit.setStatus(InventoryStatus.CONSUMED);

                if (sale != null) {
                    exit.setSale(sale);
                }

                if (dto.getReasonId() != null) {
                    exit.setReason(
                            reasonRepo.findById(dto.getReasonId())
                                    .orElseThrow(() -> new EntityNotFoundException("REASON_NOT_FOUND"))
                    );
                }

                if (reservation != null) {
                    exit.setReservation(
                            entityManager.getReference(InventoryReservation.class, reservation.getId())
                    );
                }

                movementRepo.save(exit);

                if (reservation != null) {
                    InventoryReservationDetail detail =
                            reservationDetailRepo.findDetail(reservation.getId(), a.entry.getId())
                                    .orElse(null);

                    if (detail != null) {
                        BigDecimal reserved = Optional.ofNullable(detail.getReservedQuantity())
                                .orElse(BigDecimal.ZERO);

                        BigDecimal consumed = Optional.ofNullable(detail.getConsumedQuantity())
                                .orElse(BigDecimal.ZERO);

                        BigDecimal newDetailConsumed = consumed.add(a.qty);

                        if (newDetailConsumed.compareTo(reserved) > 0) {
                            throw new IllegalStateException("OVER_CONSUMPTION_RESERVATION_DETAIL");
                        }

                        detail.setConsumedQuantity(newDetailConsumed);
                        detail.setFullyConsumed(newDetailConsumed.compareTo(reserved) >= 0);
                        reservationDetailRepo.save(detail);

                        if (sale != null) {
                            InventoryReservationConsumption consumption = new InventoryReservationConsumption();
                            consumption.setReservation(
                                    entityManager.getReference(InventoryReservation.class, reservation.getId())
                            );
                            consumption.setReservationDetail(
                                    entityManager.getReference(InventoryReservationDetail.class, detail.getId())
                            );
                            consumption.setSale(sale);
                            consumption.setProduct(product);
                            consumption.setVariant(a.entry.getVariant());
                            consumption.setQuantity(a.qty);

                            reservationConsumptionRepo.save(consumption);
                        }

                        refreshReservationStatus(reservation);
                    }
                }

                InventoryMovement managedEntry = movementRepo.findById(a.entry.getId())
                        .orElseThrow(() -> new IllegalStateException("ENTRY_NOT_FOUND"));

                BigDecimal currentConsumed = Optional.ofNullable(managedEntry.getConsumedQuantity())
                        .orElse(BigDecimal.ZERO);

                BigDecimal newConsumed = currentConsumed.add(a.qty);

                if (newConsumed.compareTo(managedEntry.getQuantity()) > 0) {
                    throw new IllegalStateException("OVER_CONSUMPTION_FIFO");
                }

                managedEntry.setConsumedQuantity(newConsumed);
                movementRepo.save(managedEntry);
            }
        }
    }

    // =========================================================
    // AVAILABLE STOCK
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAvailableStock(Long productId, Long variantId) {

        BigDecimal stock = movementRepo.findAvailableEntriesFIFOReal(productId, variantId)
                .stream()
                .map(e -> {
                    BigDecimal consumed = e.getConsumedQuantity() != null
                            ? e.getConsumedQuantity()
                            : BigDecimal.ZERO;
                    return e.getQuantity().subtract(consumed);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal reserved = reservationDetailRepo.sumReservedByProduct(
                productId,
                variantId,
                List.of(
                        ReservationStatus.RESERVED,
                        ReservationStatus.CONFIRMED,
                        ReservationStatus.PARTIALLY_USED,
                        ReservationStatus.CONSUMED
                )
        );

        return stock.subtract(reserved);
    }

    // =========================================================
    // EXIT FROM RESERVATION
    // =========================================================
    @Override
    @Transactional
    public void createExitFromReservation(
            InventoryMovement entry,
            BigDecimal quantity,
            String reference,
            Sale sale,
            InventoryReservation reservation,
            Long reasonId) {

        if (entry == null) {
            throw new IllegalArgumentException("ENTRY_NULL");
        }

        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INVALID_QUANTITY");
        }

        InventoryMovement managedEntry = movementRepo.findByIdForUpdate(entry.getId())
                .orElseThrow(() -> new IllegalStateException("ENTRY_NOT_FOUND"));

        BigDecimal currentConsumed = Optional.ofNullable(managedEntry.getConsumedQuantity())
                .orElse(BigDecimal.ZERO);

        BigDecimal newConsumed = currentConsumed.add(quantity);

        if (newConsumed.compareTo(managedEntry.getQuantity()) > 0) {
            throw new IllegalStateException("OVER_CONSUMPTION_FIFO");
        }

        InventoryMovement exit = new InventoryMovement();
        exit.setProduct(managedEntry.getProduct());
        exit.setVariant(managedEntry.getVariant());
        exit.setType(TYPE_EXIT);
        exit.setSubtype(InventorySubtype.SALE);
        exit.setQuantity(quantity.negate());
        exit.setUnitCost(managedEntry.getUnitCost());
        exit.setTotalCost(quantity.multiply(managedEntry.getUnitCost()).negate());
        exit.setReference(reference != null ? reference : "RESERVATION_EXIT");
        exit.setStatus(InventoryStatus.CONSUMED);
        exit.setSourceEntry(managedEntry);

        if (sale != null) {
            exit.setSale(
                    saleRepo.findById(sale.getId()).orElse(sale)
            );
        }

        if (reservation != null) {
            exit.setReservation(
                    entityManager.getReference(InventoryReservation.class, reservation.getId())
            );
        }

        if (reasonId != null) {
            exit.setReason(
                    entityManager.getReference(InventoryReason.class, reasonId)
            );
        }

        exit.setTimeStamp(LocalDateTime.now());
        exit.setDate(LocalDate.now());

        movementRepo.save(exit);

        managedEntry.setConsumedQuantity(newConsumed);
        movementRepo.save(managedEntry);

        if (reservation != null) {
            InventoryReservation managedReservation = reservationRepo.findById(reservation.getId())
                    .orElseThrow(() -> new IllegalStateException("RESERVATION_NOT_FOUND"));

            InventoryReservationDetail detail = reservationDetailRepo
                    .findDetail(managedReservation.getId(), managedEntry.getId())
                    .orElseThrow(() -> new IllegalStateException("RESERVATION_DETAIL_NOT_FOUND"));

            BigDecimal reserved = Optional.ofNullable(detail.getReservedQuantity())
                    .orElse(BigDecimal.ZERO);

            BigDecimal consumed = Optional.ofNullable(detail.getConsumedQuantity())
                    .orElse(BigDecimal.ZERO);

            BigDecimal newDetailConsumed = consumed.add(quantity);

            if (newDetailConsumed.compareTo(reserved) > 0) {
                throw new IllegalStateException("OVER_CONSUMPTION_RESERVATION_DETAIL");
            }

            detail.setConsumedQuantity(newDetailConsumed);
            detail.setFullyConsumed(newDetailConsumed.compareTo(reserved) >= 0);
            reservationDetailRepo.save(detail);

            if (sale != null) {
                InventoryReservationConsumption consumption = new InventoryReservationConsumption();
                consumption.setReservation(managedReservation);
                consumption.setReservationDetail(detail);
                consumption.setSale(sale);
                consumption.setProduct(managedEntry.getProduct());
                consumption.setVariant(managedEntry.getVariant());
                consumption.setQuantity(quantity);

                reservationConsumptionRepo.save(consumption);
            }

            refreshReservationStatus(managedReservation);
        }
    }

    // =========================================================
    // MANUAL EXIT FIFO
    // =========================================================
    @Override
    @Transactional
    public void registerManualExitFIFO(List<ManualInventoryExitReqDTO> request) {

        validate(request);

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        for (ManualInventoryExitReqDTO dto : request) {

            if (dto.getQuantity() == null || dto.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("INVALID_QUANTITY");
            }

            if (dto.getProductId() == null) {
                throw new IllegalArgumentException("PRODUCT_NOT_FOUND");
            }

            if (dto.getVariantId() == null) {
                throw new IllegalArgumentException("VARIANT_NOT_FOUND");
            }

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("PRODUCT_NOT_FOUND"));

            ProductVariant variant = variantRepo.findById(dto.getVariantId())
                    .orElseThrow(() -> new IllegalArgumentException("VARIANT_NOT_FOUND"));

            BigDecimal qtyToConsume = dto.getQuantity();

            BigDecimal available = getAvailableStock(product.getId(), variant.getId());
            if (available.compareTo(qtyToConsume) < 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK");
            }

            movementRepo.lockByProduct(product.getId());

            List<InventoryMovement> fifo = movementRepo.findAvailableStockFIFO(
                    product.getId(),
                    variant.getId()
            );

            BigDecimal remaining = qtyToConsume;

            for (InventoryMovement entry : fifo) {

                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal availableQty = entry.getAvailableQuantity();
                if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal used = remaining.min(availableQty);

                InventoryMovement exit = new InventoryMovement();
                exit.setProduct(product);
                exit.setVariant(variant);
                exit.setQuantity(used.negate());
                exit.setUnitCost(entry.getUnitCost());
                exit.setTotalCost(entry.getUnitCost().multiply(used).negate());
                exit.setType(TYPE_EXIT);
                exit.setSubtype(dto.getSubtype() != null
                        ? dto.getSubtype()
                        : InventorySubtype.MANUAL_ADJUSTMENT);

                exit.setReference(
                        dto.getReference() != null && !dto.getReference().isBlank()
                                ? dto.getReference()
                                : "OUT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                );

                InventoryReason reason = reasonRepo.findById(dto.getReasonId())
                        .orElseThrow(() -> new IllegalArgumentException("REASON_NOT_FOUND"));

                exit.setReason(reason);
                exit.setDate(today);
                exit.setTimeStamp(now);
                exit.setSourceEntry(entry);
                exit.setStatus(InventoryStatus.CONSUMED);

                movementRepo.save(exit);

                BigDecimal newConsumed = Optional.ofNullable(entry.getConsumedQuantity())
                        .orElse(BigDecimal.ZERO)
                        .add(used);

                if (newConsumed.compareTo(entry.getQuantity()) > 0) {
                    throw new IllegalStateException("OVER_CONSUMPTION_FIFO");
                }

                entry.setConsumedQuantity(newConsumed);
                movementRepo.save(entry);

                remaining = remaining.subtract(used);
            }

            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalStateException("FIFO_INSUFFICIENT");
            }
        }
    }

    // =========================================================
    // HELPERS
    // =========================================================
    private void validate(List<?> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("EMPTY_REQUEST");
        }
    }

    private ProductVariant resolveVariant(Long id) {
        if (id == null) return null;
        return variantRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("VARIANT_NOT_FOUND"));
    }

    private UnitOfMeasure requireUom(Product p) {
        if (p.getUnitOfMeasure() == null || p.getUnitOfMeasure().getConversionFactor() == null) {
            throw new IllegalStateException("INVALID_UOM");
        }
        return p.getUnitOfMeasure();
    }

    private void lock(Long productId) {
        movementRepo.lockByProduct(productId);
    }

    private AllocationResult allocate(Long productId, Long variantId, BigDecimal qty) {

        List<InventoryMovement> entries =
                movementRepo.findEntriesFIFOForUpdate(productId, variantId);

        BigDecimal remaining = qty;
        List<FifoAllocation> list = new ArrayList<>();

        for (InventoryMovement e : entries) {

            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;

            BigDecimal used = movementRepo.sumExitsByEntry(e.getId());

            BigDecimal available = e.getQuantity()
                    .subtract(used)
                    .max(BigDecimal.ZERO);

            if (available.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal take = available.min(remaining);

            list.add(new FifoAllocation(e, take));
            remaining = remaining.subtract(take);
        }

        return new AllocationResult(list, remaining);
    }

    private void refreshReservationStatus(InventoryReservation reservation) {

        boolean allConsumed = reservation.getDetails() != null
                && !reservation.getDetails().isEmpty()
                && reservation.getDetails().stream()
                .allMatch(d -> Boolean.TRUE.equals(d.getFullyConsumed()));

        boolean hasConsumption = reservation.getDetails() != null
                && reservation.getDetails().stream()
                .anyMatch(d -> d.getConsumedQuantity() != null
                        && d.getConsumedQuantity().compareTo(BigDecimal.ZERO) > 0);

        if (allConsumed) {
            reservation.setStatus(ReservationStatus.CLOSED);
            reservation.setUsedAt(LocalDate.now());
        } else if (hasConsumption) {
            reservation.setStatus(ReservationStatus.CONSUMED);
            if (reservation.getUsedAt() == null) {
                reservation.setUsedAt(LocalDate.now());
            }
        } else {
            reservation.setStatus(ReservationStatus.RESERVED);
        }

        reservationRepo.save(reservation);
    }

    private static class FifoAllocation {
        InventoryMovement entry;
        BigDecimal qty;

        FifoAllocation(InventoryMovement e, BigDecimal q) {
            this.entry = e;
            this.qty = q;
        }
    }

    private static class AllocationResult {
        List<FifoAllocation> allocations;
        BigDecimal remaining;

        AllocationResult(List<FifoAllocation> a, BigDecimal r) {
            this.allocations = a;
            this.remaining = r;
        }
    }
}






