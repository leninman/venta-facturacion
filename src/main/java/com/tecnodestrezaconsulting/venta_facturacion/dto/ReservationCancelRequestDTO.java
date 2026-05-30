package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.util.List;

@Data
public class ReservationCancelRequestDTO {

    private List<Long> reservationIds;
}
