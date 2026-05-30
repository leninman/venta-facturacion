package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums;



import java.math.BigDecimal;

public enum TaxCode {

    G("G", new BigDecimal("0.16"), new BigDecimal("16")),
    R("R", new BigDecimal("0.08"), new BigDecimal("8")),
    E("E", BigDecimal.ZERO, BigDecimal.ZERO);

    private final String code;
    private final BigDecimal rate;
    private final BigDecimal percent;

    TaxCode(String code, BigDecimal rate, BigDecimal percent) {
        this.code = code;
        this.rate = rate;
        this.percent = percent;
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public BigDecimal getPercent() {
        return percent;
    }

    public static TaxCode fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("TAX_CODE_REQUIRED");
        }

        String normalized = code.trim().toUpperCase();

        for (TaxCode value : values()) {
            if (value.code.equals(normalized)) {
                return value;
            }
        }

        throw new IllegalArgumentException("INVALID_TAX_CODE: " + code);
    }
}
