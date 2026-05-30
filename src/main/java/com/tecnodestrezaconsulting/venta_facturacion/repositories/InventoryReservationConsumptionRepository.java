package com.tecnodestrezaconsulting.venta_facturacion.repositories;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReservationConsumption;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryReservationConsumptionRepository
        extends JpaRepository<InventoryReservationConsumption, Long> {

    // =====================================================
    // Consumos por reserva
    // =====================================================
    List<InventoryReservationConsumption> findByReservationId(Long reservationId);

    // =====================================================
    // Consumos por venta (útil para auditoría/factura)
    // =====================================================
    //List<InventoryReservationConsumption> findBySaleId(Long saleId);
    List<InventoryReservationConsumption> findBySaleId(Long saleId);

    // =====================================================
    // Consumos por reserva + producto (opcional)
    // =====================================================
    List<InventoryReservationConsumption> findByReservationIdAndProductId(
            Long reservationId,
            Long productId
    );

    boolean existsByReservationId(Long reservationId);

}
