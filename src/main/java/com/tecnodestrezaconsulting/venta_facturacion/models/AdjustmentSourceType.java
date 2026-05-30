package com.tecnodestrezaconsulting.venta_facturacion.models;

public enum AdjustmentSourceType {

    // 🧑‍💻 Ajuste manual hecho por usuario
    MANUAL,

    // 📦 Entrada por recepción de compra
    PURCHASE_RECEIPT,

    // 🔁 Devolución de compra al proveedor
    PURCHASE_RETURN,

    // 🔁 Devolución de venta del cliente
    SALE_RETURN,

    // ⚙️ Corrección automática del sistema
    SYSTEM_CORRECTION
}
