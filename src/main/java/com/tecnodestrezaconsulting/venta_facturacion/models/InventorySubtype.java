package com.tecnodestrezaconsulting.venta_facturacion.models;

public enum InventorySubtype {

    // =========================
    // COMPRAS
    // =========================
    PURCHASE,
    PURCHASE_RETURN,

    // =========================
    // VENTAS
    // =========================
    SALE,
    SALE_RETURN,

    // =========================
    // AJUSTES / OPERACIONES
    // =========================
    MANUAL_ADJUSTMENT,
    INVENTORY_LOAD,

    // =========================
    // SISTEMA (opcional futuro)
    // =========================
    SYSTEM
}
