package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.InventoryExitDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;



/*@Service
@RequiredArgsConstructor
public class DispatchSale {

    private final SaleRepository saleRepo;
    private final IInventoryServiceProductList inventoryService;
    private final InventoryReservationRepository reservationRepo;
    private final InventoryReservationDetailRepository reservationDetailRepo;
    private final InventoryMovementRepository movementRepo;

    // =====================================================
    // DTO BUILDER
    // =====================================================
    private InventoryExitDTO buildDirectSaleExitDTO(
            Sale sale,
            SaleItem item,
            Long reasonId
    ) {

        InventoryExitDTO dto = new InventoryExitDTO();

        dto.setProductId(item.getProduct().getId());

        dto.setVariantId(
                item.getVariant() != null
                        ? item.getVariant().getId()
                        : null
        );

        dto.setQuantity(item.getQuantity());

        dto.setReference("DIRECT_" + sale.getInvoiceNumber());

        dto.setSubtype(InventorySubtype.SALE);

        dto.setSaleId(sale.getId());
        dto.setReasonId(reasonId);

        // =====================================================
        // RESERVAS AHORA SON POR ITEM (NO POR SALE)
        // =====================================================
        List<InventoryReservation> reservations =
                reservationRepo.findBySale_Id(sale.getId());

        InventoryReservation matchedReservation = findMatchingReservation(reservations, item);

        if (matchedReservation != null) {
            dto.setReservationId(matchedReservation.getId());
        }

        return dto;
    }

    // =====================================================
    // MAIN FLOW
    // =====================================================
    @Transactional
    public void dispatchSale(Long saleId, Long reasonId) {
        dispatchSale(saleId, reasonId, null);
    }

    @Transactional
    public void dispatchSale(Long saleId, Long reasonId, String reservationCode) {

        if (saleId == null) {
            throw new IllegalArgumentException("SALE_ID_NULL");
        }

        Sale sale = saleRepo.findByIdWithItems(saleId)
                .orElseThrow(() -> new IllegalArgumentException("SALE_NOT_FOUND"));

        if (sale.getStatus() != DocumentStatus.CONFIRMED) {
            throw new IllegalStateException("SALE_NOT_CONFIRMED");
        }

        // =====================================================
        // 1) DISPATCH CON RESERVA ESPECÍFICA
        // =====================================================
        if (reservationCode != null && !reservationCode.isBlank()) {



            List<InventoryReservation> reservations =
                    reservationRepo.findForDispatchByCode(reservationCode);

            if (reservations.isEmpty()) {
                throw new IllegalStateException("RESERVATION_NOT_FOUND");
            }

            InventoryReservation reservation = reservations.get(0);

            boolean exitCreated = false;

            for (SaleItem item : sale.getItems()) {

                BigDecimal qtyToDispatch = item.getQuantity() != null
                        ? item.getQuantity()
                        : BigDecimal.ZERO;

                if (qtyToDispatch.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                InventoryReservationDetail detail =
                        findMatchingReservationDetail(reservation, item);

                if (detail == null || detail.getEntry() == null) {
                    throw new IllegalStateException("RESERVATION_DETAIL_NOT_FOUND");
                }

                inventoryService.createExitFromReservation(
                        detail.getEntry(),
                        qtyToDispatch,
                        sale.getInvoiceNumber(),
                        sale,
                        reservation,
                        reasonId
                );

                exitCreated = true;
            }

            BigDecimal reservedTotal = reservation.getDetails().stream()
                    .map(d -> d.getReservedQuantity() != null ? d.getReservedQuantity() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal exitedTotal = movementRepo.sumExitQuantityByReservationId(reservation.getId());

            if (exitedTotal.compareTo(reservedTotal) >= 0) {
                reservation.setStatus(ReservationStatus.CLOSED);
                reservation.setUsedAt(LocalDate.now());
            } else if (exitCreated) {
                reservation.setStatus(ReservationStatus.CONSUMED);
            } else {
                reservation.setStatus(ReservationStatus.RESERVED);
            }

            reservationRepo.saveAndFlush(reservation);

        } else {

            // =====================================================
            // 2) VENTA DIRECTA (SIN RESERVA)
            // =====================================================
            List<InventoryExitDTO> dtos = sale.getItems().stream()
                    .map(item -> buildDirectSaleExitDTO(sale, item, reasonId))
                    .toList();

            inventoryService.registerInventoryExitFIFO(dtos);
        }

        sale.setStatus(DocumentStatus.POSTED);
        saleRepo.save(sale);
    }

    // =====================================================
    // MATCH RESERVA POR ITEM (CORRECTO MODELO)
    // =====================================================
    private InventoryReservation findMatchingReservation(
            List<InventoryReservation> reservations,
            SaleItem item
    ) {

        Long productId = item.getProduct().getId();
        Long variantId = item.getVariant() != null ? item.getVariant().getId() : null;

        for (InventoryReservation reservation : reservations) {

            if (reservation.getDetails() == null) continue;

            boolean match = reservation.getDetails().stream().anyMatch(d -> {

                if (d.getEntry() == null || d.getEntry().getProduct() == null) {
                    return false;
                }

                Long detailProductId = d.getEntry().getProduct().getId();
                Long detailVariantId = d.getEntry().getVariant() != null
                        ? d.getEntry().getVariant().getId()
                        : null;

                boolean productMatch = detailProductId.equals(productId);

                boolean variantMatch =
                        (detailVariantId == null && variantId == null)
                                || (detailVariantId != null && detailVariantId.equals(variantId));

                return productMatch && variantMatch;
            });

            if (match) return reservation;
        }

        return null;
    }

    // =====================================================
    // DETAIL MATCH (AJUSTADO)
    // =====================================================
    private InventoryReservationDetail findMatchingReservationDetail(
            InventoryReservation reservation,
            SaleItem item
    ) {

        if (reservation.getDetails() == null) {
            return null;
        }

        Long productId = item.getProduct().getId();
        Long variantId = item.getVariant() != null ? item.getVariant().getId() : null;

        for (InventoryReservationDetail d : reservation.getDetails()) {

            if (d.getEntry() == null || d.getEntry().getProduct() == null) {
                continue;
            }

            Long detailProductId = d.getEntry().getProduct().getId();
            Long detailVariantId = d.getEntry().getVariant() != null
                    ? d.getEntry().getVariant().getId()
                    : null;

            boolean productMatch = detailProductId.equals(productId);

            boolean variantMatch =
                    (detailVariantId == null && variantId == null)
                            || (detailVariantId != null && detailVariantId.equals(variantId));

            if (productMatch && variantMatch) {
                return d;
            }
        }

        return null;
    }
}*/

@Service
@RequiredArgsConstructor
public class DispatchSale {

    private final SaleRepository saleRepo;
    private final IInventoryServiceProductList inventoryService;
    private final InventoryReservationRepository reservationRepo;
    private final InventoryReservationDetailRepository reservationDetailRepo;
    private final InventoryMovementRepository movementRepo;
    private final InventoryReservationConsumptionRepository consumptionRepo;

    // =====================================================
    // DTO BUILDER (VENTA DIRECTA)
    // =====================================================
    private InventoryExitDTO buildDirectSaleExitDTO(
            Sale sale,
            SaleItem item,
            Long reasonId
    ) {

        InventoryExitDTO dto = new InventoryExitDTO();

        dto.setProductId(item.getProduct().getId());
        dto.setVariantId(item.getVariant() != null ? item.getVariant().getId() : null);
        dto.setQuantity(item.getQuantity());
        dto.setReference("DIRECT_" + sale.getInvoiceNumber());
        dto.setSubtype(InventorySubtype.SALE);

        dto.setSaleId(sale.getId());
        dto.setReasonId(reasonId);

        return dto;
    }

    // =====================================================
    // MAIN FLOW
    // =====================================================
    @Transactional
    public void dispatchSale(Long saleId, Long reasonId, String reservationCode) {

        if (saleId == null) {
            throw new IllegalArgumentException("SALE_ID_NULL");
        }

        // =====================================================
        // 1. SALE
        // =====================================================
        Sale sale = saleRepo.findByIdWithItems(saleId)
                .orElseThrow(() -> new IllegalArgumentException("SALE_NOT_FOUND"));

        if (sale.getStatus() != DocumentStatus.CONFIRMED) {
            throw new IllegalStateException("SALE_NOT_CONFIRMED");
        }

        // =====================================================
        // 2. CONSUMPTION (FUENTE DE TRAZABILIDAD DE LA VENTA)
        // =====================================================
        List<InventoryReservationConsumption> consumptions =
                consumptionRepo.findBySaleId(sale.getId());

        // =====================================================
        // 3. CASO CON RESERVA ESPECÍFICA
        // =====================================================
        if (reservationCode != null && !reservationCode.isBlank()) {

            List<InventoryReservation> reservations =
                    reservationRepo.findForDispatchByCode(reservationCode);

            if (reservations.isEmpty()) {
                throw new IllegalStateException("RESERVATION_NOT_FOUND");
            }

            InventoryReservation reservation = reservations.get(0);

            boolean exitCreated = false;

            for (SaleItem item : sale.getItems()) {

                BigDecimal qtyToDispatch =
                        item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;

                if (qtyToDispatch.compareTo(BigDecimal.ZERO) <= 0) continue;

                InventoryReservationDetail detail =
                        findMatchingReservationDetail(reservation, item);

                if (detail == null || detail.getEntry() == null) {
                    throw new IllegalStateException("RESERVATION_DETAIL_NOT_FOUND");
                }

                inventoryService.createExitFromReservation(
                        detail.getEntry(),
                        qtyToDispatch,
                        sale.getInvoiceNumber(),
                        sale,
                        reservation,
                        reasonId
                );

                exitCreated = true;
            }

            BigDecimal reservedTotal = reservation.getDetails().stream()
                    .map(d -> d.getReservedQuantity() != null ? d.getReservedQuantity() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal exitedTotal =
                    movementRepo.sumExitQuantityByReservationId(reservation.getId());

            if (exitedTotal.compareTo(reservedTotal) >= 0) {
                reservation.setStatus(ReservationStatus.CLOSED);
                reservation.setUsedAt(LocalDate.now());
            } else if (exitCreated) {
                reservation.setStatus(ReservationStatus.CONSUMED);
            } else {
                reservation.setStatus(ReservationStatus.RESERVED);
            }

            reservationRepo.saveAndFlush(reservation);

        } else {

            // =====================================================
            // 4. VENTA DIRECTA (SIN RESERVA)
            // =====================================================
            List<InventoryExitDTO> dtos = sale.getItems().stream()
                    .map(item -> buildDirectSaleExitDTO(sale, item, reasonId))
                    .toList();

            inventoryService.registerInventoryExitFIFO(dtos);
        }

        // =====================================================
        // 5. VALIDACIÓN BASADA EN CONSUMPTION (REGLA NUEVA)
        // =====================================================
        if (consumptions.isEmpty()) {
            throw new IllegalStateException("NO_CONSUMPTION_FOUND_FOR_SALE");
        }

        // =====================================================
        // 6. POST SALE
        // =====================================================
        sale.setStatus(DocumentStatus.POSTED);
        saleRepo.save(sale);
    }

    // =====================================================
    // MATCH RESERVA
    // =====================================================
    private InventoryReservationDetail findMatchingReservationDetail(
            InventoryReservation reservation,
            SaleItem item
    ) {

        if (reservation.getDetails() == null) return null;

        Long productId = item.getProduct().getId();
        Long variantId = item.getVariant() != null ? item.getVariant().getId() : null;

        for (InventoryReservationDetail d : reservation.getDetails()) {

            if (d.getEntry() == null || d.getEntry().getProduct() == null) {
                continue;
            }

            Long detailProductId = d.getEntry().getProduct().getId();
            Long detailVariantId = d.getEntry().getVariant() != null
                    ? d.getEntry().getVariant().getId()
                    : null;

            boolean productMatch = detailProductId.equals(productId);

            boolean variantMatch =
                    (detailVariantId == null && variantId == null)
                            || (detailVariantId != null && detailVariantId.equals(variantId));

            if (productMatch && variantMatch) {
                return d;
            }
        }

        return null;
    }
}