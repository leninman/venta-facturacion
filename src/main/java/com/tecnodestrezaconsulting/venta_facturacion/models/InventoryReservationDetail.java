package com.tecnodestrezaconsulting.venta_facturacion.models;


import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Data;

@Entity
@Data
public class InventoryReservationDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 Reservación padre
    @ManyToOne(optional = false)
    private InventoryReservation reservation;

    // 🔗 Lote (Inventory Entry)
    @ManyToOne(optional = false)
    private InventoryMovement entry;

    // 📦 Cantidad originalmente reservada de ese lote
    @Column(nullable = false)
    private BigDecimal reservedQuantity = BigDecimal.ZERO;

    // 📉 Cantidad ya consumida en ventas (FIFO usage)
    @Column(nullable = false)
    private BigDecimal consumedQuantity = BigDecimal.ZERO;

    // 🧠 (OPCIONAL pero MUY útil)
    // indica si esta línea ya fue completamente usada
    @Column(nullable = false)
    private Boolean fullyConsumed = false;
}
