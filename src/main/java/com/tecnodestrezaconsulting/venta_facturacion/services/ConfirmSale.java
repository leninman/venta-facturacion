package com.tecnodestrezaconsulting.venta_facturacion.services;


import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


//2. confirmSale()
//reserva FIFO real (InventoryReservation + Details)

/*@Service
@RequiredArgsConstructor
public class ConfirmSale {

    private final SaleRepository saleRepo;
    private final InventoryReservationRepository reservationRepo;
    private final InventoryMovementRepository inventoryMovementRepo;
    private final InventoryReservationDetailRepository reservationDetailRepo;
    private final ProductRepository productRepo;
    private final IInventoryServiceProductList inventoryServiceProductListImpl;




    @Transactional
    public void confirmSale(Long saleId, String reservationCode) {

        // =====================================================
        // 1. BUSCAR VENTA
        // =====================================================
        Sale sale = saleRepo.findByIdWithItems(saleId)
                .orElseThrow(() -> new IllegalArgumentException("SALE_NOT_FOUND"));

        // =====================================================
        // 2. VALIDAR ESTADO
        // =====================================================
        if (sale.getStatus() != DocumentStatus.DRAFT) {
            throw new IllegalStateException("SALE_ALREADY_CONFIRMED");
        }

        // =====================================================
        // 3. CASO A: VIENE reservationCode
        //    -> SOLO se usa ESA reserva exacta
        // =====================================================
        if (reservationCode != null && !reservationCode.isBlank()) {

            InventoryReservation reservation = reservationRepo
                    .findForUpdateByCode(reservationCode)
                    .orElseThrow(() -> new IllegalArgumentException("RESERVATION_NOT_FOUND"));

            if (reservation.getStatus() != ReservationStatus.RESERVED) {
                throw new IllegalStateException("INVALID_RESERVATION_STATUS");
            }

            if (reservation.getSale() != null) {
                throw new IllegalStateException("RESERVATION_ALREADY_ASSIGNED");
            }

            // =====================================================
            // Buscar el item de la venta que coincide con la reserva
            // =====================================================
            SaleItem matchedItem = sale.getItems().stream()
                    .filter(item -> {
                        boolean sameProduct = item.getProduct().getId()
                                .equals(reservation.getProduct().getId());

                        boolean sameVariant =
                                (item.getVariant() == null && reservation.getVariant() == null)
                                        || (item.getVariant() != null
                                        && reservation.getVariant() != null
                                        && item.getVariant().getId().equals(reservation.getVariant().getId()));

                        return sameProduct && sameVariant;
                    })
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("RESERVATION_SALE_MISMATCH"));

            BigDecimal requestedQty = matchedItem.getQuantity();
            BigDecimal reservedQty = reservation.getReservedQuantity();

            if (requestedQty.compareTo(reservedQty) > 0) {
                throw new IllegalStateException("RESERVATION_QTY_NOT_ENOUGH");
            }


            BigDecimal remaining = reservedQty.subtract(requestedQty);

            reservation.setReservedQuantity(remaining);

            if (remaining.compareTo(BigDecimal.ZERO) == 0) {
                reservation.setStatus(ReservationStatus.CONFIRMED);
            } else {
                reservation.setStatus(ReservationStatus.PARTIALLY_USED);//Esto debería ser PARTIALLY_USED
            }

            reservation.setSale(sale);
            reservation.setReference(sale.getInvoiceNumber());
            reservation.setStatus(ReservationStatus.CONFIRMED);
            reservationRepo.save(reservation);

            sale.setStatus(DocumentStatus.CONFIRMED);
            saleRepo.save(sale);
            return;
        }

        // =====================================================
        // 4. CASO B: SIN reservationCode
        //    -> VENTA DIRECTA
        //    -> debe respetar reservas activas globales
        // =====================================================
        for (SaleItem item : sale.getItems()) {

            if (item.getQuantity() == null ||
                    item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("INVALID_QTY");
            }

            Long productId = item.getProduct().getId();
            Long variantId = item.getVariant() != null ? item.getVariant().getId() : null;

            BigDecimal requestedQty = item.getQuantity();

            // =====================================================
            // 4.1 Validar stock real DESCONTANDO reservas activas
            // =====================================================
            BigDecimal available = inventoryServiceProductListImpl
                    .getAvailableStock(productId, variantId);

            if (available.compareTo(requestedQty) < 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK");
            }

            // =====================================================
            // 4.2 Bloqueo para evitar carreras
            // =====================================================
            inventoryMovementRepo.lockByProduct(productId);
            reservationRepo.lockActiveByProduct(productId);

            // =====================================================
            // 4.3 Crear reserva nueva ligada a esta venta
            // =====================================================
            InventoryReservation reservation = new InventoryReservation();
            reservation.setSale(sale);
            reservation.setProduct(item.getProduct());
            reservation.setVariant(item.getVariant());
            reservation.setReservedQuantity(requestedQty);
            reservation.setStatus(ReservationStatus.RESERVED);
            reservation.setReservationDate(LocalDate.now());
            reservation.setReference(sale.getInvoiceNumber());

            List<InventoryReservationDetail> details = new ArrayList<>();
            BigDecimal remaining = requestedQty;

            List<InventoryMovement> fifo =
                    inventoryMovementRepo.findAvailableStockFIFO(productId, variantId);

            for (InventoryMovement entry : fifo) {

                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal availableQty = entry.getAvailableQuantity();
                if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal qty = remaining.min(availableQty);

                InventoryReservationDetail detail = new InventoryReservationDetail();
                detail.setReservation(reservation);
                detail.setEntry(entry);
                detail.setReservedQuantity(qty);
                detail.setConsumedQuantity(BigDecimal.ZERO);
                detail.setFullyConsumed(false);

                details.add(detail);
                remaining = remaining.subtract(qty);
            }

            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK_FIFO");
            }

            reservation.setDetails(details);
            reservationRepo.save(reservation);
        }

        // =====================================================
        // 5. CONFIRMAR VENTA
        // =====================================================
        sale.setStatus(DocumentStatus.CONFIRMED);
        saleRepo.save(sale);
    }


}*/


/*///////////////////////////////////////////////////////////////////////////////////////////////////////*/
/*/////////////////////////////////////CODIGO PARCIALMENTE BUENO/////////////////////////////////////////*/
/*///////////////////////////////////////////////////////////////////////////////////////////////////////*/
/*@Service
@RequiredArgsConstructor
public class ConfirmSale {

    private final SaleRepository saleRepo;
    private final InventoryReservationRepository reservationRepo;
    private final InventoryMovementRepository inventoryMovementRepo;
    private final InventoryReservationDetailRepository reservationDetailRepo;
    private final InventoryReservationConsumptionRepository reservationConsumptionRepo;
    private final IInventoryServiceProductList inventoryServiceProductListImpl;

    @Transactional
    public void confirmSale(Long saleId, String reservationCode) {

        // =====================================================
        // 1. BUSCAR VENTA
        // =====================================================
        Sale sale = saleRepo.findByIdWithItems(saleId)
                .orElseThrow(() -> new IllegalArgumentException("SALE_NOT_FOUND"));

        // =====================================================
        // 2. VALIDAR ESTADO
        // =====================================================
        if (sale.getStatus() != DocumentStatus.DRAFT) {
            throw new IllegalStateException("SALE_ALREADY_CONFIRMED");
        }

        // =====================================================
        // 3. CASO A: VIENE reservationCode
        //    -> usa ESA reserva exacta
        //    -> permite consumo parcial
        //    -> NO modifica reservedQuantity
        //    -> crea trazabilidad en InventoryReservationConsumption
        // =====================================================
        if (reservationCode != null && !reservationCode.isBlank()) {

            InventoryReservation reservation = reservationRepo
                    .findForUpdateByCode(reservationCode)
                    .orElseThrow(() -> new IllegalArgumentException("RESERVATION_NOT_FOUND"));

            if (reservation.getStatus() == ReservationStatus.CONSUMED) {
                throw new IllegalStateException("RESERVATION_ALREADY_CONSUMED");
            }

            if (reservation.getStatus() != ReservationStatus.RESERVED
                    && reservation.getStatus() != ReservationStatus.PARTIALLY_USED) {
                throw new IllegalStateException("INVALID_RESERVATION_STATUS");
            }

            // =====================================================
            // Consumir cada item de la venta contra FIFO de ESA reserva
            // =====================================================
            for (SaleItem item : sale.getItems()) {

                if (item.getQuantity() == null ||
                        item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("INVALID_QTY");
                }

                Long productId = item.getProduct().getId();
                Long variantId = item.getVariant() != null ? item.getVariant().getId() : null;
                BigDecimal remainingToConsume = item.getQuantity();

                List<InventoryReservationDetail> details =
                        reservationDetailRepo.findConsumableDetails(
                                reservation.getId(),
                                productId,
                                variantId
                        );

                if (details.isEmpty()) {
                    throw new IllegalStateException("RESERVATION_SALE_MISMATCH");
                }

                for (InventoryReservationDetail detail : details) {

                    if (remainingToConsume.compareTo(BigDecimal.ZERO) <= 0) {
                        break;
                    }

                    BigDecimal availableInDetail = detail.getReservedQuantity()
                            .subtract(detail.getConsumedQuantity());

                    if (availableInDetail.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }

                    BigDecimal qtyToConsume = remainingToConsume.min(availableInDetail);

                    detail.setConsumedQuantity(
                            detail.getConsumedQuantity().add(qtyToConsume)
                    );

                    detail.setFullyConsumed(
                            detail.getConsumedQuantity()
                                    .compareTo(detail.getReservedQuantity()) == 0
                    );

                    reservationDetailRepo.save(detail);

                    // =====================================================
                    // TRACHA DE CONSUMO POR VENTA
                    // =====================================================
                    InventoryReservationConsumption consumption = new InventoryReservationConsumption();
                    consumption.setReservation(reservation);
                    consumption.setReservationDetail(detail);
                    consumption.setSale(sale);
                    consumption.setProduct(item.getProduct());
                    consumption.setVariant(item.getVariant());
                    consumption.setQuantity(qtyToConsume);

                    reservationConsumptionRepo.save(consumption);

                    remainingToConsume = remainingToConsume.subtract(qtyToConsume);
                }

                if (remainingToConsume.compareTo(BigDecimal.ZERO) > 0) {
                    throw new IllegalStateException("RESERVATION_QTY_NOT_ENOUGH");
                }
            }

            // =====================================================
            // Actualizar estado de la reserva cabecera
            // =====================================================
            boolean anyPending = reservationDetailRepo
                    .existsByReservationIdAndFullyConsumedFalse(reservation.getId());

            if (anyPending) {
                reservation.setStatus(ReservationStatus.PARTIALLY_USED);
            } else {
                reservation.setStatus(ReservationStatus.CONSUMED);
            }

            reservation.setUsedAt(LocalDate.now());
            reservationRepo.save(reservation);

            sale.setStatus(DocumentStatus.CONFIRMED);
            saleRepo.save(sale);
            return;
        }

        // =====================================================
        // 4. CASO B: SIN reservationCode
        //    -> venta directa
        //    -> respeta reservas activas globales
        //    -> crea una reserva nueva ligada a esta venta
        // =====================================================
        for (SaleItem item : sale.getItems()) {

            if (item.getQuantity() == null ||
                    item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("INVALID_QTY");
            }

            Long productId = item.getProduct().getId();
            Long variantId = item.getVariant() != null ? item.getVariant().getId() : null;
            BigDecimal requestedQty = item.getQuantity();

            BigDecimal available = inventoryServiceProductListImpl
                    .getAvailableStock(productId, variantId);

            if (available.compareTo(requestedQty) < 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK");
            }

            inventoryMovementRepo.lockByProduct(productId);
            reservationRepo.lockActiveByProduct(productId);

            InventoryReservation reservation = new InventoryReservation();
            reservation.setSale(sale);
            reservation.setProduct(item.getProduct());
            reservation.setVariant(item.getVariant());
            reservation.setReservedQuantity(requestedQty);
            reservation.setStatus(ReservationStatus.RESERVED);
            reservation.setReservationDate(LocalDate.now());
            reservation.setReference(sale.getInvoiceNumber());

            List<InventoryReservationDetail> details = new ArrayList<>();
            BigDecimal remaining = requestedQty;

            List<InventoryMovement> fifo =
                    inventoryMovementRepo.findAvailableStockFIFO(productId, variantId);

            for (InventoryMovement entry : fifo) {

                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal availableQty = entry.getAvailableQuantity();
                if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal qty = remaining.min(availableQty);

                InventoryReservationDetail detail = new InventoryReservationDetail();
                detail.setReservation(reservation);
                detail.setEntry(entry);
                detail.setReservedQuantity(qty);
                detail.setConsumedQuantity(BigDecimal.ZERO);
                detail.setFullyConsumed(false);

                details.add(detail);
                remaining = remaining.subtract(qty);
            }

            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK_FIFO");
            }

            reservation.setDetails(details);
            reservationRepo.save(reservation);
        }

        // =====================================================
        // 5. CONFIRMAR VENTA
        // =====================================================
        sale.setStatus(DocumentStatus.CONFIRMED);
        saleRepo.save(sale);
    }
}*/


@Service
@RequiredArgsConstructor
public class ConfirmSale {

    private final SaleRepository saleRepo;
    private final InventoryReservationRepository reservationRepo;
    private final InventoryMovementRepository inventoryMovementRepo;
    private final InventoryReservationDetailRepository reservationDetailRepo;
    private final InventoryReservationConsumptionRepository reservationConsumptionRepo;
    private final IInventoryServiceProductList inventoryServiceProductListImpl;

    @Transactional
    public void confirmSale(Long saleId, String reservationCode) {

        // =====================================================
        // 1. SALE
        // =====================================================
        Sale sale = saleRepo.findByIdWithItems(saleId)
                .orElseThrow(() -> new IllegalArgumentException("SALE_NOT_FOUND"));

        if (sale.getStatus() != DocumentStatus.DRAFT) {
            throw new IllegalStateException("SALE_ALREADY_CONFIRMED");
        }

        // =====================================================
        // CASO A: CON RESERVA (PREORDER)
        // =====================================================
        if (reservationCode != null && !reservationCode.isBlank()) {

            InventoryReservation reservation = reservationRepo
                    .findForUpdateByCode(reservationCode)
                    .orElseThrow(() -> new IllegalArgumentException("RESERVATION_NOT_FOUND"));

            if (reservation.getStatus() == ReservationStatus.CONSUMED
                    || reservation.getStatus() == ReservationStatus.CLOSED
                    || reservation.getStatus() == ReservationStatus.CANCELLED) {

                throw new IllegalStateException("RESERVATION_NOT_AVAILABLE");
            }

            // =====================================================
            // TIPO DE RESERVA
            // =====================================================
            reservation.setType(ReservationType.PREORDER_SALE);

            // =====================================================
            // CONSUMIR STOCK RESERVADO
            // =====================================================
            for (SaleItem item : sale.getItems()) {

                Long productId = item.getProduct().getId();

                Long variantId = item.getVariant() != null
                        ? item.getVariant().getId()
                        : null;

                BigDecimal qty = item.getQuantity();

                List<InventoryReservationDetail> details =
                        reservationDetailRepo.findConsumableDetails(
                                reservation.getId(),
                                productId,
                                variantId
                        );

                if (details.isEmpty()) {
                    throw new IllegalStateException("RESERVATION_SALE_MISMATCH");
                }

                BigDecimal remaining = qty;

                for (InventoryReservationDetail d : details) {

                    if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                        break;
                    }

                    BigDecimal available = d.getReservedQuantity()
                            .subtract(d.getConsumedQuantity());

                    if (available.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }

                    BigDecimal consume = remaining.min(available);

                    // =====================================================
                    // ACTUALIZAR DETAIL
                    // =====================================================
                    d.setConsumedQuantity(
                            d.getConsumedQuantity().add(consume)
                    );

                    d.setFullyConsumed(
                            d.getConsumedQuantity()
                                    .compareTo(d.getReservedQuantity()) == 0
                    );

                    reservationDetailRepo.save(d);

                    // =====================================================
                    // TRAZABILIDAD CONSUMPTION
                    // =====================================================
                    InventoryReservationConsumption c =
                            new InventoryReservationConsumption();

                    c.setReservation(reservation);
                    c.setReservationDetail(d);
                    c.setSale(sale);
                    c.setProduct(item.getProduct());
                    c.setVariant(item.getVariant());
                    c.setQuantity(consume);

                    reservationConsumptionRepo.save(c);

                    remaining = remaining.subtract(consume);
                }

                if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                    throw new IllegalStateException("RESERVATION_QTY_NOT_ENOUGH");
                }
            }

            // =====================================================
            // VALIDAR SI QUEDA PENDIENTE
            // =====================================================
            boolean pending = reservationDetailRepo
                    .existsByReservationIdAndFullyConsumedFalse(
                            reservation.getId()
                    );

            reservation.setStatus(
                    pending
                            ? ReservationStatus.PARTIALLY_USED
                            : ReservationStatus.CONSUMED
            );

            reservation.setUsedAt(LocalDate.now());

            reservationRepo.save(reservation);

            // =====================================================
            // CONFIRMAR VENTA
            // =====================================================
            sale.setStatus(DocumentStatus.CONFIRMED);
            saleRepo.save(sale);

            return;
        }

        // =====================================================
        // CASO B: VENTA DIRECTA
        // =====================================================
        for (SaleItem item : sale.getItems()) {

            Long productId = item.getProduct().getId();

            Long variantId = item.getVariant() != null
                    ? item.getVariant().getId()
                    : null;

            BigDecimal requestedQty = item.getQuantity();

            // =====================================================
            // 1. LOCK RESERVAS ACTIVAS
            // =====================================================
            reservationRepo.lockActiveByProduct(productId, variantId);

            // =====================================================
            // 2. STOCK DISPONIBLE
            // =====================================================
            BigDecimal available =
                    inventoryServiceProductListImpl
                            .getAvailableStock(productId, variantId);

            // =====================================================
            // 3. STOCK BLOQUEADO
            // =====================================================
            BigDecimal blockedStock =
                    reservationDetailRepo.sumBlockedByProduct(
                            productId,
                            variantId
                    );

            // =====================================================
            // 4. STOCK REAL
            // =====================================================
            BigDecimal disponible = available.subtract(blockedStock);

            System.out.println("=== STOCK CHECK ===");
            System.out.println("blockedStock: " + blockedStock);
            System.out.println("available: " + available);
            System.out.println("disponible: " + disponible);
            System.out.println("requested: " + requestedQty);

            if (disponible.compareTo(requestedQty) < 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK");
            }

            // =====================================================
            // 5. LOCK MOVIMIENTOS
            // =====================================================
            inventoryMovementRepo.lockByProduct(productId, variantId);

            // =====================================================
            // 6. CREAR RESERVA AUTOMÁTICA
            // =====================================================
            InventoryReservation reservation =
                    new InventoryReservation();

            reservation.setProduct(item.getProduct());
            reservation.setVariant(item.getVariant());
            reservation.setReservedQuantity(requestedQty);

            // 🔥 DIRECT SALE
            reservation.setType(ReservationType.DIRECT_SALE);

            reservation.setStatus(ReservationStatus.CONSUMED);
            reservation.setReservationDate(LocalDate.now());
            reservation.setUsedAt(LocalDate.now());

            List<InventoryReservationDetail> details =
                    new ArrayList<>();

            BigDecimal remaining = requestedQty;

            List<InventoryMovement> fifo =
                    inventoryMovementRepo.findAvailableStockFIFO(
                            productId,
                            variantId
                    );

            for (InventoryMovement entry : fifo) {

                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal availableQty =
                        entry.getAvailableQuantity();

                if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal qty = remaining.min(availableQty);

                InventoryReservationDetail d =
                        new InventoryReservationDetail();

                d.setReservation(reservation);
                d.setEntry(entry);

                // =====================================================
                // DIRECT SALE = CONSUMIDO INMEDIATAMENTE
                // =====================================================
                d.setReservedQuantity(qty);
                d.setConsumedQuantity(qty);
                d.setFullyConsumed(true);

                details.add(d);

                remaining = remaining.subtract(qty);
            }

            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalStateException("INSUFFICIENT_STOCK_FIFO");
            }

            reservation.setDetails(details);

            reservationRepo.save(reservation);

            // =====================================================
            // CREAR CONSUMPTIONS
            // =====================================================
            for (InventoryReservationDetail d : reservation.getDetails()) {

                InventoryReservationConsumption c =
                        new InventoryReservationConsumption();

                c.setSale(sale);
                c.setReservation(reservation);
                c.setReservationDetail(d);

                c.setProduct(item.getProduct());
                c.setVariant(item.getVariant());

                c.setQuantity(d.getReservedQuantity());

                reservationConsumptionRepo.save(c);
            }
        }

        // =====================================================
        // CONFIRMAR VENTA
        // =====================================================
        sale.setStatus(DocumentStatus.CONFIRMED);

        saleRepo.save(sale);
    }
}