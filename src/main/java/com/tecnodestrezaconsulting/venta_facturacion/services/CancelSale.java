package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.InventoryReservationConsumptionRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.InventoryReservationDetailRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.InventoryReservationRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CancelSale {

    private final SaleRepository saleRepository;
    private final InventoryReservationDetailRepository detailRepo;
    private final InventoryReservationRepository reservationRepo;
    private final InventoryReservationConsumptionRepository consumptionRepo;

    @Transactional
    public void cancelSale(Long saleId) {

        // =====================================================
        // 1. BUSCAR VENTA
        // =====================================================
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new RuntimeException("SALE_NOT_FOUND"));

        // =====================================================
        // 2. VALIDACIONES
        // =====================================================
        if (sale.getStatus() == DocumentStatus.CANCELLED) {
            throw new IllegalStateException("SALE_ALREADY_CANCELLED");
        }

        // =====================================================
        // 3. BUSCAR CONSUMOS ASOCIADOS A LA VENTA
        // =====================================================
        List<InventoryReservationConsumption> consumptions =
                consumptionRepo.findBySaleId(sale.getId());

        if (consumptions.isEmpty()) {
            throw new RuntimeException("CONSUMPTION_NOT_FOUND");
        }

        // =====================================================
        // 4. VALIDAR QUE NO HAYA CONSUMO REAL EN INVENTARIO
        // =====================================================
        for (InventoryReservationConsumption consumption : consumptions) {

            boolean hasConsumption = detailRepo
                    .existsConsumedQuantityByReservationId(consumption.getReservation().getId());


            if (hasConsumption) {
                throw new IllegalStateException("RESERVATION_ALREADY_HAS_CONSUMPTION");
            }
        }

        // =====================================================
        // 5. LIBERAR RESERVAS RELACIONADAS (DERIVADAS)
        // =====================================================
        List<Long> reservationIds = consumptions.stream()
                .map(c -> c.getReservation().getId())
                .distinct()
                .toList();

        List<InventoryReservation> reservations =
                reservationRepo.findByIdIn(reservationIds);

        for (InventoryReservation reservation : reservations) {

            reservation.setStatus(ReservationStatus.CANCELLED);
            reservationRepo.save(reservation);
        }

        // =====================================================
        // 6. CANCELAR VENTA
        // =====================================================
        sale.setStatus(DocumentStatus.CANCELLED);
        saleRepository.save(sale);
    }
}