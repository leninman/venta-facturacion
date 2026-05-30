package com.tecnodestrezaconsulting.venta_facturacion.models;

public enum InventoryStatus {

    AVAILABLE, /*Se puede vender / consumir sin restricciones*/
    RESERVED, /*Stock apartado para una venta o pedido*/
    QUARANTINE, /*Stock en cuarentena, puede ser por una inspección de calidad o por un problema identificado, no se puede vender ni consumir hasta que se resuelva la situación*/
    REJECTED, /*Stock rechazado por calidad o por alguna razón, no se puede vender ni consumir*/
    PENDING_APPROVAL, /*Stock que está en proceso de aprobación para ser utilizado, puede ser por una solicitud de compra o un ajuste de inventario*/
    CONSUMED /*Stock que ya ha sido consumido o vendido, no está disponible para futuras ventas o consumo*/
}