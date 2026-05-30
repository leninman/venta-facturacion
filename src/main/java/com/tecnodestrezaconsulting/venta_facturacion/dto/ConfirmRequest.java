package com.tecnodestrezaconsulting.venta_facturacion.dto;

import java.util.List;

public class ConfirmRequest {
    private List<Long> reservationIds;

    public List<Long> getReservationIds() {
        return reservationIds;
    }

    public void setReservationIds(List<Long> reservationIds) {
        this.reservationIds = reservationIds;
    }
}
