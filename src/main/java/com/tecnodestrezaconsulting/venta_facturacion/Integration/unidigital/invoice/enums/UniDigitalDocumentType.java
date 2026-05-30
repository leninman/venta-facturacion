package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums;



public enum UniDigitalDocumentType {

    FA("FA"),
    NC("NC"),
    ND("ND"),
    GD("GD"),
    RR("RR"),
    RI("RI");

    private final String code;

    UniDigitalDocumentType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
